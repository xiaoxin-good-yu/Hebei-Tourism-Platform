package com.travel.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.constants.ErrorInfo;
import com.common.exceptions.BadRequestException;
import com.common.utils.JsonUtils;
import com.common.utils.StringUtils;
import com.esotericsoftware.minlog.Log;
import com.pojo.domain.View;
import com.pojo.domain.ViewDetail;
import com.pojo.vo.ViewDetailVO;
import com.pojo.vo.poi.PoiWithIdResponse;
import com.pojo.vo.poi.WeatherResponse;
import com.travel.mapper.ViewDetailMapper;
import com.travel.service.ViewDetailService;
import com.travel.service.ViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ViewDetailServiceImpl extends ServiceImpl<ViewDetailMapper, ViewDetail> implements ViewDetailService {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final ViewService viewService;

    @Override
    public ViewDetailVO viewDetailQuery(String viewId) {

        if (StringUtils.isBlank(viewId)) {
            throw new BadRequestException("详情内容为空");
        }

        LambdaQueryWrapper<View> ViewQueryWrapper = new LambdaQueryWrapper<>();
        ViewQueryWrapper.eq(View::getViewId, viewId);
        View view = viewService.getOne(ViewQueryWrapper);
        if (view == null) {
            throw new BadRequestException("该景点内容暂时不进行开放浏览");
        }

        // 查询数据库
        LambdaQueryWrapper<ViewDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ViewDetail::getViewId, viewId);
        ViewDetail viewDetail = this.getOne(queryWrapper);
        if (viewDetail == null) {
            // 数据库为空，调用接口
            PoiWithIdResponse poiWithIdResponse = this.getViewDetail(viewId);
            if (poiWithIdResponse == null || CollectionUtil.isEmpty(poiWithIdResponse.getPois())) {
                return null;
            }
            List<PoiWithIdResponse.POI> poiList = poiWithIdResponse.getPois();
            PoiWithIdResponse.POI poi = poiList.get(0);
            ViewDetail newViewDetail = new ViewDetail();
            newViewDetail.setViewId(viewId);
            newViewDetail.setName(poi.getName());
            newViewDetail.setLocation(poi.getLocation());
            newViewDetail.setAddress(poi.getAddress());
            newViewDetail.setCityname(poi.getCityname());
            newViewDetail.setCitycode(poi.getCitycode());
            newViewDetail.setAdname(poi.getAdname());
            newViewDetail.setAdcode(poi.getAdcode());
            newViewDetail.setType(poi.getType());
            PoiWithIdResponse.Business business = poi.getBusiness();
            if (business != null) {
                newViewDetail.setTel(business.getTel());
                newViewDetail.setRating(business.getRating());
                String cost = business.getCost();
                if (cost != null && !cost.trim().isEmpty()) {
                    try {
                        newViewDetail.setCost(new BigDecimal(cost));
                    } catch (Exception e) {
                        log.error("转换价格失败：{}", cost);
                    }
                }
            }
            PoiWithIdResponse.NaviInfo navi = poi.getNavi();
            if (navi != null) {
                newViewDetail.setNaviPoiid(navi.getNavi_poiid());
            }
            List<PoiWithIdResponse.Photo> photos = poi.getPhotos();
            if (CollectionUtil.isNotEmpty(photos)) {
                List<String> urlList = photos.stream()
                        .map(PoiWithIdResponse.Photo::getUrl).toList();
                if (CollectionUtil.isNotEmpty(urlList)) {
                    newViewDetail.setUrl(String.join(",", urlList));
                }
            }
            this.save(newViewDetail);
        }

        // 再次查询数据库
        viewDetail = this.getOne(queryWrapper);
        if (viewDetail == null) {
            return null;
        }

        ViewDetailVO viewDetailVO = new ViewDetailVO();
        viewDetailVO.setName(viewDetail.getName());
        viewDetailVO.setLocation(viewDetail.getLocation());
        viewDetailVO.setAddress(viewDetail.getAddress());
        viewDetailVO.setPhone(viewDetail.getTel());
        viewDetailVO.setCost(viewDetail.getCost());
        viewDetailVO.setOpenTimeWeek(view.getOpenTimeWeek());
        viewDetailVO.setUrl(viewDetail.getUrl());
        viewDetailVO.setDescription(viewDetail.getDescription());

        WeatherResponse weatherResponse = this.getWeather(viewDetail.getAdcode());
        if (weatherResponse != null) {
            List<WeatherResponse.LiveWeather> lives = weatherResponse.getLives();
            if (CollectionUtil.isNotEmpty(lives)) {
                WeatherResponse.LiveWeather liveWeather = lives.get(0);
                viewDetailVO.setWeather(liveWeather.getWeather());
                viewDetailVO.setTemperature(liveWeather.getTemperature());
                viewDetailVO.setWindPower(liveWeather.getWindpower());
                viewDetailVO.setHumidity(liveWeather.getHumidity());
            }
        }

        return viewDetailVO;
    }

    private PoiWithIdResponse getViewDetail(String viewId) {
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_ID_URL);
        if (httpUrl == null) {
            throw new IllegalArgumentException(ErrorInfo.Msg.URL_PARSE_ERROR);
        }

        HttpUrl url = httpUrl.newBuilder()
                .addQueryParameter("key", webApiKey)
                .addQueryParameter("id", viewId)
                .addQueryParameter("show_fields", "children,business,indoor,navi,photos")
                .build();

        Request newRequest = new Request.Builder()
                .url(url)
                .get()
                .build();

        OkHttpClient client = new OkHttpClient();
        try {
            try (Response response = client.newCall(newRequest).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.error("获取详情异常");
                    return null;
                }
                String result = response.body().string();
                PoiWithIdResponse poiWithIdResponse = JsonUtils.fromJson(result, PoiWithIdResponse.class);
                if (poiWithIdResponse != null) {
                    return poiWithIdResponse;
                }
            }
        } catch (Exception e) {
            Log.error("获取详情接口异常", e);
            throw new RuntimeException(e);
        }
        return null;
    }

    private WeatherResponse getWeather(String adCode) {

        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_WEATHER_URL);
        if (httpUrl == null) {
            throw new IllegalArgumentException(ErrorInfo.Msg.URL_PARSE_ERROR);
        }

        HttpUrl url = httpUrl.newBuilder()
                .addQueryParameter("key", webApiKey)
                .addQueryParameter("city", adCode)
                .addQueryParameter("extensions", "base")  //返回实况天气
                .build();

        Request newRequest = new Request.Builder()
                .url(url)
                .get()
                .build();

        OkHttpClient client = new OkHttpClient();
        try {
            try (Response response = client.newCall(newRequest).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.error("获取天气异常");
                    return null;
                }
                String result = response.body().string();
                WeatherResponse weatherResponse = JsonUtils.fromJson(result, WeatherResponse.class);
                if (weatherResponse != null) {
                    return weatherResponse;
                }
            }
        } catch (IOException e) {
            Log.error("获取天气接口异常", e);
            return null;
        }
        return null;
    }
}
