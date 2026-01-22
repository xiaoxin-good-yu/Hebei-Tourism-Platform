package com.travel.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.constants.ErrorInfo;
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

@Component
@Slf4j
@RequiredArgsConstructor
public class ViewTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final ViewService viewService;

    @PostConstruct
    @Scheduled(cron = "0 0 1 1/1 * ?")
    public void viewListUpdate() {
        log.info("开始更新景点列表到数据库");
        // 调用API查询所有景点列表
        List<View> viewList = new ArrayList<>();

        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_SEARCH_URL);
        if (httpUrl == null) {
            throw new IllegalArgumentException(ErrorInfo.Msg.URL_PARSE_ERROR);
        }

        // 使用静态客户端复用连接池，避免资源耗尽
        OkHttpClient client = new OkHttpClient();
        int pageSize = 20; // 提高单页查询数量，减少请求次数


        for (int i = 1; i <= 100; i++) {
            HttpUrl url = httpUrl.newBuilder()
                    .addQueryParameter("key", webApiKey)
                    .addQueryParameter("types", ApiConstants.API_TYPE)
                    .addQueryParameter("region", ApiConstants.API_REGION)
                    .addQueryParameter("city_limit", String.valueOf(true))
                    .addQueryParameter("show_fields", "children,business,indoor,navi,photos")
                    .addQueryParameter("page_size", String.valueOf(pageSize))
                    .addQueryParameter("page_num", String.valueOf(i))
                    .build();

            Request newRequest = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            try {
                try (Response response = client.newCall(newRequest).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        throw new RuntimeException(ErrorInfo.Msg.API_ERROR);
                    }

                    String result = response.body().string();

                    PoiResponse poiResponse = JsonUtils.fromJson(result, PoiResponse.class);
                    if (poiResponse == null) {
                        throw new RuntimeException(ErrorInfo.Msg.API_ERROR);
                    }
                    List<PoiResponse.POI> poiList = poiResponse.getPois();
                    if (CollectionUtil.isEmpty(poiList)) {
                        break;
                    }

                    for (PoiResponse.POI poi : poiList) {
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
                        viewList.add(view);
                    }
                }
            } catch (IOException e) {
                log.error("调用高德API异常", e);
                // 不抛出运行时异常中断整个循环，而是记录错误
            }
        }

        log.info("更新景点列表成功，共有{}条数据", viewList.size());
        // 比对更新数据库
        viewService.saveOrUpdateByViewId(viewList);
    }

}
