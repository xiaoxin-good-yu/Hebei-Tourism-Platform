package com.content.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.content.domain.po.Restaurant;
import com.content.domain.vo.poi.PoiResponse;
import com.content.service.RestaurantService;
import com.google.common.util.concurrent.RateLimiter;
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
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class RestaurantTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final RestaurantService restaurantService;

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS) // 连接超时延长到 15s
            .readTimeout(30, TimeUnit.SECONDS)    // 读取超时延长到 30s
            .writeTimeout(15, TimeUnit.SECONDS)   // 写入超时延长到 15s
            .connectionPool(new okhttp3.ConnectionPool(50, 5, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)       // 开启失败重试
            .build();

    // 增加线程池核心线程数以提高并发度，同时使用自定义线程工厂设置有意义的名称
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            Math.max(4, Runtime.getRuntime().availableProcessors()),
            r -> {
                Thread t = new Thread(r, "RestaurantTask-Worker-" + java.util.UUID.randomUUID().toString().substring(0, 6));
                t.setDaemon(true);
                return t;
            }
    );

    // 引入全局限流器，高德免费版 QPS 限制为 3，这里设为 2.8 留出一定安全余量
    @SuppressWarnings("UnstableApiUsage")
    private final RateLimiter rateLimiter = RateLimiter.create(2.8);

    private final Set<String> diFangSet = Arrays.stream(ApiConstants.API_FOOD_TYPE_DiFang.split(",")).collect(Collectors.toSet());
    private final Set<String> huoGuoSet = Arrays.stream(ApiConstants.API_FOOD_TYPE_HuoGuo.split(",")).collect(Collectors.toSet());
    private final Set<String> xiCanSet = Arrays.stream(ApiConstants.API_FOOD_TYPE_XiCai.split(",")).collect(Collectors.toSet());
    private final Set<String> kuaiCanSet = Arrays.stream(ApiConstants.API_FOOD_TYPE_KuaCai.split(",")).collect(Collectors.toSet());

    // 每天凌晨2点执行
    @Scheduled(cron = "0 0 2 1/1 * ?")
    public void foodListUpdate() {
        log.info("开始更新美食餐厅列表到数据库");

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
                rateLimiter.acquire();

                try (Response response = CLIENT.newCall(newRequest).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        log.warn("请求API失败: {}, code: {}", url, response.code());
                        if (response.code() == 429 || response.code() == 403) {
                            // 触发限流，额外休眠一段时间
                            try {
                                TimeUnit.SECONDS.sleep(2);
                            } catch (InterruptedException ignored) {}
                        }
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

            // 优化 location_point 设置
            String location = poi.getLocation();
            if (location != null && !location.isEmpty()) {
                String[] split = location.split(",");
                if (split.length == 2) {
                    restaurant.setLocationPoint("POINT(" + split[0] + " " + split[1] + ")");
                }
            }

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
                        restaurant.setCost(generateRandomCost(poi));
                    }
                } else {
                    restaurant.setCost(generateRandomCost(poi));
                }
            } else {
                restaurant.setCost(generateRandomCost(poi));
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

            String typeCode = Arrays.stream(poi.getTypecode()
                    .split("\\|")).toList().get(0);
            if (diFangSet.contains(typeCode)) {
                restaurant.setCategory(1);
            } else if (poi.getName().contains("烧烤")) {
                restaurant.setCategory(2);
            } else if (huoGuoSet.contains(typeCode)) {
                restaurant.setCategory(3);
            } else if (xiCanSet.contains(typeCode)) {
                restaurant.setCategory(4);
            } else if (kuaiCanSet.contains(typeCode)) {
                restaurant.setCategory(5);
            } else if (poi.getName().contains("自助")) {
                restaurant.setCategory(6);
            }
            return restaurant;

        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }

    private BigDecimal generateRandomCost(PoiResponse.POI poi) {
        String type = poi.getType() != null ? poi.getType() : "";
        String name = poi.getName() != null ? poi.getName() : "";
        
        int basePrice = 50;
        int randomRange = 50;

        // 根据名称或类型简单推断餐饮级别
        if (name.contains("大酒店") || name.contains("私房菜") || name.contains("海鲜") || type.contains("外国餐厅") || type.contains("海鲜")) {
            basePrice = 120;
            randomRange = 150;
        } else if (name.contains("火锅") || name.contains("烤肉") || name.contains("自助") || type.contains("火锅")) {
            basePrice = 80;
            randomRange = 80;
        } else if (name.contains("小吃") || name.contains("面") || name.contains("粉") || name.contains("快餐") || type.contains("快餐") || type.contains("小吃")) {
            basePrice = 15;
            randomRange = 30;
        } else if (name.contains("咖啡") || name.contains("茶") || type.contains("咖啡厅") || type.contains("茶艺馆")) {
            basePrice = 30;
            randomRange = 40;
        }

        int finalPrice = basePrice + (int) (Math.random() * randomRange);
        return new BigDecimal(finalPrice);
    }

//    @Override
//    public void run(ApplicationArguments args) throws Exception {
//        // 在项目启动后，异步执行一次任务，不会阻塞主线程启动
//        CompletableFuture.runAsync(this::foodListUpdate);
//    }
}
