package com.content.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.content.domain.po.Restaurant;
import com.content.domain.vo.poi.PoiResponse;
import com.content.service.RestaurantService;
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
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
@RequiredArgsConstructor
public class RestaurantTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final RestaurantService restaurantService;

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS) // 连接超时延长到 30s
            .readTimeout(30, TimeUnit.SECONDS)    // 读取超时延长到 30s
            .writeTimeout(30, TimeUnit.SECONDS)   // 写入超时延长到 30s
            .retryOnConnectionFailure(true)       // 开启失败重试
            .build();

    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    // 全局限流相关变量
    private final Object lock = new Object();
    private long lastRequestTime = 0L;
    private static final long MIN_REQUEST_INTERVAL = 350L; // 350ms间隔 -> ~2.85 QPS

    /**
     * 获取API请求令牌，实现全局限流
     */
    private void acquireToken() {
        synchronized (lock) {
            long now = System.currentTimeMillis();
            long timePassed = now - lastRequestTime;
            if (timePassed < MIN_REQUEST_INTERVAL) {
                try {
                    TimeUnit.MILLISECONDS.sleep(MIN_REQUEST_INTERVAL - timePassed);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Rate limiter interrupted", e);
                }
            }
            lastRequestTime = System.currentTimeMillis();
        }
    }

    // 每天凌晨2点执行
    @Scheduled(cron = "0 0 2 1/1 * ?")
    public void foodListUpdate() {
        log.info("开始更新美食餐厅列表到数据库");
        // todo 优化定时任务美食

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

        AtomicInteger totalCount = new AtomicInteger(0);
        List<CompletableFuture<Void>> futures = regionList.stream()
                .map(region -> CompletableFuture.runAsync(() -> processRegion(region, totalCount), executorService))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("所有区域美食餐厅列表更新完成, 任务数: {}, 总数据量: {}", futures.size(), totalCount.get());
    }

    private void processRegion(String region, AtomicInteger totalCount) {
        log.info("开始处理区域: {}", region);
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_SEARCH_URL);
        if (httpUrl == null) {
            log.error("URL解析失败");
            return;
        }

        int pageSize = 20;
        // 使用Map去重，避免同一个批次内有重复的restaurant_id
        Map<String, Restaurant> batchMap = new HashMap<>();
        int regionCount = 0;

        String apiFoodType = ApiConstants.API_FOOD_TYPE;
        List<String> apiFoodList = Arrays.stream(apiFoodType.split("\\|")).toList();

        for (String foodType : apiFoodList) {
            for (int i = 1; i <= 100; i++) {
                HttpUrl url = httpUrl.newBuilder()
                        .addQueryParameter("key", webApiKey)
                        .addQueryParameter("types", foodType) // Use API_FOOD_TYPE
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

                // 获取令牌，全局限流
                acquireToken();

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
                        log.info("Region: {}, Page: {}, List is empty, break.", region, i);
                        break;
                    }

                    regionCount += poiList.size();
                    totalCount.addAndGet(poiList.size());

                    for (PoiResponse.POI poi : poiList) {
                        Restaurant restaurant = convertToFood(poi);
                        if (restaurant != null) {
                            batchMap.put(restaurant.getRestaurantId(), restaurant);
                        }
                    }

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

        if (!batchMap.isEmpty()) {
            saveBatch(new ArrayList<>(batchMap.values()));
        }
        log.info("区域 {} 处理完成，共获取数据: {} 条", region, regionCount);
    }

    private void saveBatch(List<Restaurant> list) {
        try {
            if (CollectionUtil.isNotEmpty(list)) {
                restaurantService.saveOrUpdateByRestaurantId(list);
                list.clear();
            }
        } catch (Exception e) {
            log.error("批量保存美食数据失败", e);
        }
    }

    private Restaurant convertToFood(PoiResponse.POI poi) {
        try {
            Restaurant restaurant = new Restaurant();
            restaurant.setRestaurantId(poi.getId());
            restaurant.setName(poi.getName());
            restaurant.setLocation(poi.getLocation());
            restaurant.setAddress(poi.getAddress());
            restaurant.setCityName(poi.getCityname());
            restaurant.setAdName(poi.getAdname());
            restaurant.setTypeCode(poi.getTypecode());
            restaurant.setType(poi.getType());

            PoiResponse.Business business = poi.getBusiness();
            if (business != null) {
                restaurant.setOpenTimeToday(business.getOpentime_today());
                restaurant.setOpenTimeWeek(business.getOpentime_week());
                restaurant.setRating(business.getRating());
                restaurant.setTel(business.getTel());
                restaurant.setTag(business.getTag());
                String cost = business.getCost();
                if (cost != null && !cost.trim().isEmpty()) {
                    try {
                        restaurant.setCost(new BigDecimal(cost));
                    } catch (NumberFormatException e) {
                        // log.warn("费用数据格式错误: {}", cost);
                        restaurant.setCost(null);
                    }
                }
            }
            PoiResponse.NaviInfo navi = poi.getNavi();
            if (navi != null) {
                restaurant.setNaviPoiid(navi.getNavi_poiid());
            }
            List<PoiResponse.Photo> photos = poi.getPhotos();
            if (CollectionUtil.isNotEmpty(photos)) {
                List<String> imageUrls = new ArrayList<>();
                for (PoiResponse.Photo photo : photos) {
                    imageUrls.add(photo.getUrl());
                }
                String imageUrl = String.join(",", imageUrls);
                restaurant.setImageUrl(imageUrl);
            }
            return restaurant;
        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }

//    @Override
//    public void run(ApplicationArguments args) throws Exception {
//        // 在项目启动后，异步执行一次任务，不会阻塞主线程启动
//        CompletableFuture.runAsync(this::foodListUpdate);
//    }
}
