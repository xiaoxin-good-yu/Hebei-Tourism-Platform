package com.content.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.content.domain.po.Hotel;
import com.content.domain.vo.poi.PoiResponse;
import com.content.service.HotelService;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    // 高德API并发限制(QPS<3)，使用 RateLimiter 控制速率，允许并发
    private final ExecutorService executorService = Executors.newFixedThreadPool(3);

    // 速率控制相关
    private final Object rateLock = new Object();
    private long nextAvailableTime = 0L;
    // 最小间隔时间 (ms): 1000ms / 3次 ≈ 333ms，取 350ms 保证安全
    private static final long MIN_INTERVAL = 350L;

    private void acquireRateLimit() {
        long waitTime;
        synchronized (rateLock) {
            long now = System.currentTimeMillis();
            // 如果下一次可用时间在过去，重置为当前时间
            if (nextAvailableTime < now) {
                nextAvailableTime = now;
            }
            // 计算需要等待的时间
            waitTime = nextAvailableTime - now;
            // 更新下一次可用时间
            nextAvailableTime += MIN_INTERVAL;
        }

        if (waitTime > 0) {
            try {
                TimeUnit.MILLISECONDS.sleep(waitTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /*@Override
    public void run(ApplicationArguments args) {
        // 在项目启动后，异步执行一次任务，不会阻塞主线程启动
        CompletableFuture.runAsync(this::hotelListUpdate);
    }*/

    @Scheduled(cron = "0 0 3 1/1 * ?")
    public void hotelListUpdate() {
        log.info("开始更新酒店列表到数据库");
        // todo 优化定时任务酒店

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
        // 优化4: 分批次保存数据，使用Map去重，避免同一个批次内有重复的hotel_id
        Map<String, Hotel> batchMap = new HashMap<>();
        int regionCount = 0;

        String apiHotelType = ApiConstants.API_HOTEL_TYPE;
        List<String> apiHotelList = Arrays.stream(apiHotelType.split("\\|")).toList();

        for (String type : apiHotelList) {
            for (int i = 1; i <= 100; i++) {
                HttpUrl url = httpUrl.newBuilder()
                        .addQueryParameter("key", webApiKey)
                        .addQueryParameter("types", type)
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

                // 获取令牌，控制请求速率
                acquireRateLimit();

                try (Response response = CLIENT.newCall(newRequest).execute()) {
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
                            batchMap.put(hotel.getHotelId(), hotel);
                        }
                    }

                    // 每收集100条数据保存一次
                    if (batchMap.size() >= 100) {
                        saveBatch(new ArrayList<>(batchMap.values()));
                        batchMap.clear();
                    }

                } catch (IOException e) {
                    log.error("调用高德API异常, region: {}, page: {}", region, i, e);
                } catch (Exception e) {
                    log.error("处理数据异常, region: {}, page: {}", region, i, e);
                }
            }
        }

        // 保存剩余数据
        if (!batchMap.isEmpty()) {
            saveBatch(new ArrayList<>(batchMap.values()));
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
            hotel.setAdName(poi.getAdname());
            hotel.setAddress(poi.getAddress());
            hotel.setTypecode(poi.getTypecode());
            
            // 设置空间字段
            if (poi.getLocation() != null && !poi.getLocation().isEmpty()) {
                String[] split = poi.getLocation().split(",");
                if (split.length == 2) {
                    // WKT 格式: POINT(lng lat)
                    hotel.setLocationPoint("POINT(" + split[0] + " " + split[1] + ")");
                }
            }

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
