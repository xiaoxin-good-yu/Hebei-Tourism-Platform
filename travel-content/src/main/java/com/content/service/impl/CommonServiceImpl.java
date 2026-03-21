package com.content.service.impl;

import com.common.utils.JsonUtils;
import com.content.domain.vo.CityVO;
import com.content.domain.vo.poi.WebIpResponse;
import com.content.domain.po.CityCode;
import com.content.service.CityCodeService;
import com.content.service.CommonService;
import lombok.RequiredArgsConstructor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class CommonServiceImpl implements CommonService {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final CityCodeService cityCodeService;

    @Override
    public CityVO getCity() {

        String url = "https://restapi.amap.com/v3/ip?key=" + webApiKey;

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try {
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return null;
                }

                String result = response.body().string();
                WebIpResponse webIpResponse = JsonUtils.fromJson(result, WebIpResponse.class);

                if (webIpResponse != null && webIpResponse.getStatus() == 1) {
                    CityVO cityVO = new CityVO();
                    // 如果返回了具体的城市名称，则使用 city，否则如果只有 province (例如直辖市或特殊定位情况)，使用 province
                    String cityName = webIpResponse.getCity();
                    if (cityName == null || cityName.isEmpty() || "[]".equals(cityName)) {
                        cityName = webIpResponse.getProvince();
                    }
                    cityVO.setCity(cityName);
                    
                    // adcode 的处理：如果是省级adcode(例如河北省 130000)，但实际上我们想定位到具体的市(比如石家庄)，高德IP定位有时只返回省
                    // 这里我们为了匹配数据库，如果返回的是省级的 adcode，我们可以根据 city 名字去 city_code 表里查一下，或者直接返回
                    String adcodeStr = webIpResponse.getAdcode() != null ? webIpResponse.getAdcode().toString() : "";
                    
                    if (cityName != null && adcodeStr.endsWith("0000")) { // 比如 130000
                        CityCode code = cityCodeService.lambdaQuery().eq(CityCode::getName, cityName).one();
                        if (code != null) {
                            adcodeStr = code.getAdCode();
                        }
                    }
                    cityVO.setAdcode(adcodeStr);
                    return cityVO;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
