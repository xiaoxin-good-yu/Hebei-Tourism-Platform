package com.travel.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.utils.JsonUtils;
import com.pojo.domain.View;
import com.pojo.vo.poi.PoiResponse;
import com.travel.service.ViewService;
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
public class ViewTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final ViewService viewService;

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    @PostConstruct
    @Scheduled(cron = "0 0 1 1/1 * ?")
    public void viewListUpdate() {
        log.info("开始更新景点列表到数据库");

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
        log.info("所有区域景点列表更新完成, 任务数: {}, 总数据量: {}", futures.size(), totalCount.get());
    }

    private void processRegion(String region, AtomicInteger totalCount) {
        log.info("开始处理区域: {}", region);
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_SEARCH_URL);
        if (httpUrl == null) {
            log.error("URL解析失败");
            return;
        }

        int pageSize = 20;
        List<View> batchList = new ArrayList<>();
        int regionCount = 0;

        for (int i = 1; i <= 500; i++) {
            HttpUrl url = httpUrl.newBuilder()
                    .addQueryParameter("key", webApiKey)
                    .addQueryParameter("types", ApiConstants.API_TYPE)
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
                // 请求间隔350毫秒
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
                    log.info("Region: {}, Page: {}, List is empty, break.", region, i);
                    break;
                }

                regionCount += poiList.size();
                totalCount.addAndGet(poiList.size());

                for (PoiResponse.POI poi : poiList) {
                    View view = convertToView(poi);
                    if (view != null) {
                        batchList.add(view);
                    }
                }

                if (batchList.size() >= 100) {
                    saveBatch(batchList);
                }

            } catch (IOException e) {
                log.error("调用高德API异常, region: {}, page: {}", region, i, e);
            } catch (Exception e) {
                log.error("处理数据异常, region: {}, page: {}", region, i, e);
            }
        }

        if (CollectionUtil.isNotEmpty(batchList)) {
            saveBatch(batchList);
        }
        log.info("区域 {} 处理完成，共获取数据: {} 条", region, regionCount);
    }

    private void saveBatch(List<View> list) {
        try {
            if (CollectionUtil.isNotEmpty(list)) {
                viewService.saveOrUpdateByViewId(list);
                list.clear();
            }
        } catch (Exception e) {
            log.error("批量保存景点数据失败", e);
        }
    }

    private View convertToView(PoiResponse.POI poi) {
        try {
            View view = new View();
            view.setViewId(poi.getId());
            view.setName(poi.getName());
            view.setLocation(poi.getLocation());
            view.setAddress(poi.getAddress());
            view.setCityName(poi.getCityname());
            view.setAdName(poi.getAdname());
            view.setTypeCode(poi.getTypecode());
            view.setType(poi.getType());

            PoiResponse.Business business = poi.getBusiness();
            if (business != null) {
                view.setOpenTimeToday(business.getOpentime_today());
                view.setOpenTimeWeek(business.getOpentime_week());
                view.setRating(business.getRating());
                view.setTel(business.getTel());
                String cost = business.getCost();
                if (cost != null && !cost.trim().isEmpty()) {
                    try {
                        view.setCost(new BigDecimal(cost));
                    } catch (NumberFormatException e) {
                        log.warn("费用数据格式错误，无法转换为BigDecimal: {}", cost);
                        view.setCost(null);
                    }
                }
            }
            PoiResponse.NaviInfo navi = poi.getNavi();
            if (navi != null) {
                view.setNaviPoiid(navi.getNavi_poiid());
            }
            List<PoiResponse.Photo> photos = poi.getPhotos();
            if (CollectionUtil.isNotEmpty(photos)) {
                List<String> imageUrls = new ArrayList<>();
                for (PoiResponse.Photo photo : photos) {
                    imageUrls.add(photo.getUrl());
                }
                String imageUrl = String.join(",", imageUrls);
                view.setImageUrl(imageUrl);
            }
            return view;
        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }
}
