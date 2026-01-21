package com.travel.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.pojo.domain.Hotel;
import com.pojo.vo.poi.PoiResponse;
import com.travel.service.HotelService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
@RequiredArgsConstructor
public class HotelTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final HotelService hotelService;

    // 优化1: 使用静态变量复用OkHttpClient，并设置超时时间
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    // 优化2: 创建线程池用于并发处理不同区域的任务
    // 高德API并发限制(QPS<3)，将线程数调整为1，配合sleep串行执行以避免限流
    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    @PostConstruct
    @Scheduled(cron = "0 0 3 1/1 * ?")
    public void hotelListUpdate() {
        log.info("开始更新酒店列表到数据库");

        List<String> regionList = List.of(
                ApiConstants.API_REGION_SHIJIAZHUANG,
                ApiConstants.API_REGION_TANGSHAN,
                ApiConstants.API_REGION_QINHUANGDAO,
                ApiConstants.API_REGION_HANDAN,
                ApiConstants.API_REGION_XINGTAI,
                ApiConstants.API_REGION_BAODING,
                ApiConstants.API_REGION_ZHANGJIAKOU,
                ApiConstants.API_REGION_CHENGDE,
                ApiConstants.API_REGION_CANGZHOU,
                ApiConstants.API_REGION_LANGFANG,
                ApiConstants.API_REGION_HENGSHUI
        );

        // 优化3: 使用CompletableFuture并行处理每个区域，提高效率
        AtomicInteger totalCount = new AtomicInteger(0);
        List<CompletableFuture<Void>> futures = regionList.stream()
                .map(region -> CompletableFuture.runAsync(() -> processRegion(region, totalCount), executorService))
                .toList();

        // 等待所有任务完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("所有区域酒店列表更新完成, 任务数: {}, 总数据量: {}", futures.size(), totalCount.get());
    }

    private void processRegion(String region, AtomicInteger totalCount) {
        log.info("开始处理区域: {}", region);
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_SEARCH_URL);
        if (httpUrl == null) {
            log.error("URL解析失败");
            return;
        }

        int pageSize = 20;
        // 优化4: 分批次保存数据，避免一次性加载过多数据到内存
        List<Hotel> batchList = new ArrayList<>();
        int regionCount = 0;

        for (int i = 1; i <= 500; i++) {
            HttpUrl url = httpUrl.newBuilder()
                    .addQueryParameter("key", webApiKey)
                    .addQueryParameter("types", ApiConstants.API_HOTEL_TYPE)
                    .addQueryParameter("region", region)
                    .addQueryParameter("city_limit", String.valueOf(true))
                    .addQueryParameter("show_fields", "children,business,indoor,navi,photos")
                    .addQueryParameter("page_size", String.valueOf(pageSize))
                    .addQueryParameter("page_num", String.valueOf(i))
                    .build();

            Request newRequest = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            try (Response response = CLIENT.newCall(newRequest).execute()) {
                // 速率限制保护：每次请求后休眠350毫秒 (1秒/3次 ≈ 333ms，稍微多一点保证安全)
                try {
                    TimeUnit.MILLISECONDS.sleep(350);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("请求API失败: {}, code: {}", url, response.code());
                    continue;
                }

                String result = response.body().string();
                PoiResponse poiResponse = JsonUtils.fromJson(result, PoiResponse.class);
                
                if (poiResponse == null) {
                    continue;
                }
                
                List<PoiResponse.POI> poiList = poiResponse.getPois();
                if (CollectionUtil.isEmpty(poiList)) {
                    // API返回的list为空，说明已经没有数据了，停止翻页
                    log.info("Region: {}, Page: {}, List is empty, break.", region, i);
                    break;
                }

                regionCount += poiList.size();
                totalCount.addAndGet(poiList.size());

                for (PoiResponse.POI poi : poiList) {
                    Hotel hotel = convertToHotel(poi);
                    if (hotel != null) {
                        batchList.add(hotel);
                    }
                }

                // 每收集100条数据保存一次
                if (batchList.size() >= 100) {
                    saveBatch(batchList);
                }

            } catch (IOException e) {
                log.error("调用高德API异常, region: {}, page: {}", region, i, e);
            } catch (Exception e) {
                log.error("处理数据异常, region: {}, page: {}", region, i, e);
            }
        }

        // 保存剩余数据
        if (CollectionUtil.isNotEmpty(batchList)) {
            saveBatch(batchList);
        }
        log.info("区域 {} 处理完成，共获取数据: {} 条", region, regionCount);
    }

    private void saveBatch(List<Hotel> list) {
        try {
            if (CollectionUtil.isNotEmpty(list)) {
                hotelService.saveOrUpdateByHotelId(list);
                list.clear();
            }
        } catch (Exception e) {
            log.error("批量保存酒店数据失败", e);
        }
    }

    private Hotel convertToHotel(PoiResponse.POI poi) {
        try {
            Hotel hotel = new Hotel();
            hotel.setHotelId(poi.getId());
            hotel.setName(poi.getName());
            hotel.setLocation(poi.getLocation());
            hotel.setCityName(poi.getCityname());
            hotel.setCityCode(poi.getCitycode());
            hotel.setAdName(poi.getAdname());
            hotel.setAdCode(poi.getAdcode());
            hotel.setAddress(poi.getAddress());
            hotel.setTypecode(poi.getTypecode());

            PoiResponse.Business business = poi.getBusiness();
            if (business != null) {
                hotel.setOpentimeToday(business.getOpentime_today());
                hotel.setOpentimeWeek(business.getOpentime_week());
                hotel.setRating(business.getRating());
                String cost = business.getCost();
                if (cost != null && !cost.trim().isEmpty()) {
                    try {
                        hotel.setCost(new BigDecimal(cost));
                    } catch (NumberFormatException e) {
                        log.warn("费用数据格式错误: {}", cost);
                        hotel.setCost(null);
                    }
                }
            }
            List<PoiResponse.Photo> photos = poi.getPhotos();
            if (CollectionUtil.isNotEmpty(photos)) {
                PoiResponse.Photo photo = photos.get(0);
                hotel.setImageUrl(photo.getUrl());
            }
            return hotel;
        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }
}
