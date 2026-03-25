package com.content.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.content.domain.po.Hotel;
import com.content.domain.vo.poi.PoiResponse;
import com.content.service.HotelService;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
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

    // 优化1: 使用静态变量复用OkHttpClient，并设置超时时间和连接池
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .connectionPool(new okhttp3.ConnectionPool(50, 5, TimeUnit.MINUTES))
            .build();

    // 优化2: 创建线程池用于并发处理不同区域的任务，动态调整核心数，自定义线程名
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            Math.max(4, Runtime.getRuntime().availableProcessors()),
            r -> {
                Thread t = new Thread(r, "HotelTask-Worker-" + java.util.UUID.randomUUID().toString().substring(0, 6));
                t.setDaemon(true);
                return t;
            }
    );

    // 优化3: 引入全局限流器，高德免费版 QPS 限制为 3，这里设为 2.8 留出一定安全余量
    @SuppressWarnings("UnstableApiUsage")
    private final RateLimiter rateLimiter = RateLimiter.create(2.8);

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

                // 获取令牌，阻塞式控制请求速率
                rateLimiter.acquire();

                try (Response response = CLIENT.newCall(newRequest).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        log.warn("请求API失败: {}, code: {}", url, response.code());
                        if (response.code() == 429 || response.code() == 403) {
                            // 触发限流或超额，额外休眠一段时间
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
                // todo 固定数据不需要更新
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
            hotel.setCreateTime(LocalDateTime.now());
            hotel.setUpdateTime(LocalDateTime.now());

            // 1. 设置品牌 (Brand)
            // 1.汉庭酒店，2如家酒店，3维也纳酒店，4全季酒店，5格林豪泰酒店，6七天连锁酒店
            String hotelName = hotel.getName() != null ? hotel.getName() : "";
            if (hotelName.contains("汉庭")) {
                hotel.setBrand(1);
            } else if (hotelName.contains("如家")) {
                hotel.setBrand(2);
            } else if (hotelName.contains("维也纳")) {
                hotel.setBrand(3);
            } else if (hotelName.contains("全季")) {
                hotel.setBrand(4);
            } else if (hotelName.contains("格林豪泰")) {
                hotel.setBrand(5);
            } else if (hotelName.contains("7天") || hotelName.contains("七天")) {
                hotel.setBrand(6);
            } else {
                hotel.setBrand(null);
            }

            // 2. 设置最低价格 (MinPrice)
            // 如果 API 返回了 cost，可以作为参考，否则根据品牌或随机生成合理价格
            BigDecimal costPrice = hotel.getCost();
            if (costPrice != null && costPrice.compareTo(BigDecimal.ZERO) > 0) {
                // 如果有人均消费，最低价大概是其 0.8 到 1.5 倍之间
                double multiplier = 0.8 + Math.random() * 0.7;
                hotel.setMinPrice(costPrice.multiply(new BigDecimal(multiplier)).setScale(0, RoundingMode.HALF_UP));
            } else {
                // 根据品牌定位给出基础价格区间
                int basePrice;
                int randomRange;
                switch (hotel.getBrand() != null ? hotel.getBrand() : 0) {
                    case 4: // 全季（中档）
                    case 3: // 维也纳（中档）
                        basePrice = 250;
                        randomRange = 150;
                        break;
                    case 1: // 汉庭
                    case 2: // 如家
                    case 5: // 格林豪泰
                    case 6: // 七天
                        basePrice = 120;
                        randomRange = 80;
                        break;
                    default: // 其他
                        // 带有"国际"、"大酒店"、"豪生"等字眼的通常比较贵
                        if (hotelName.contains("国际") || hotelName.contains("大酒店") || hotelName.contains("皇冠")) {
                            basePrice = 400;
                            randomRange = 400;
                        } else {
                            basePrice = 150;
                            randomRange = 200;
                        }
                }
                int finalPrice = basePrice + (int) (Math.random() * randomRange);
                hotel.setMinPrice(new BigDecimal(finalPrice));
            }

            // 3. 设置酒店特色 (Characteristic)
            List<String> chars = new ArrayList<>();
            if (hotelName.contains("快捷") || hotel.getBrand() != null && hotel.getBrand() > 0) {
                chars.add("经济实惠");
                chars.add("交通便利");
            }
            if (hotelName.contains("商务")) chars.add("商务出行");
            if (hotelName.contains("度假") || hotelName.contains("温泉")) {
                chars.add("休闲度假");
                chars.add("环境优美");
            }
            if (hotelName.contains("民宿") || hotelName.contains("客栈")) chars.add("特色体验");
            
            // 如果没有任何特色匹配到，给一些通用标签
            if (chars.isEmpty()) {
                if (Math.random() > 0.5) chars.add("干净卫生");
                if (Math.random() > 0.5) chars.add("免费WIFI");
                if (chars.isEmpty()) chars.add("服务周到");
            }
            hotel.setCharacteristic(String.join(",", chars));

            // 4. 设置酒店描述 (Description)
            String city = hotel.getCityName() != null ? hotel.getCityName() : "";
            String ad = hotel.getAdName() != null ? hotel.getAdName() : "";
            String locationPrefix = (!city.isEmpty() || !ad.isEmpty()) ? ("位于" + city + ad + "，") : "";
            
            String brandDesc = "";
            if (hotel.getBrand() != null && hotel.getBrand() > 0) {
                brandDesc = "作为知名连锁品牌酒店，提供标准化的优质服务。";
            } else if (hotelName.contains("国际") || hotelName.contains("大酒店")) {
                brandDesc = "设施高档完善，致力于为您提供尊贵的入住体验。";
            } else {
                brandDesc = "致力于为旅客提供温馨舒适的居住环境。";
            }
            
            String charDesc = "酒店主打" + String.join("、", chars) + "等特色，";
            String finalDesc = hotelName + locationPrefix + charDesc + brandDesc + "无论是商务出差还是休闲旅游，都是您理想的下榻之选。";
            hotel.setDescription(finalDesc);

            return hotel;
        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }

    /*@Override
    public void run(ApplicationArguments args) {
        // 在项目启动后，异步执行一次任务，不会阻塞主线程启动
        CompletableFuture.runAsync(this::hotelListUpdate);
    }*/
}
