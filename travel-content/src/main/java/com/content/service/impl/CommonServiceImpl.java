package com.content.service.impl;

import com.common.utils.JsonUtils;
import com.content.domain.vo.CityVO;
import com.content.domain.vo.poi.WebIpResponse;
import com.content.service.CommonService;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class CommonServiceImpl implements CommonService {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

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
                    cityVO.setCity(webIpResponse.getCity());
                    cityVO.setAdcode(webIpResponse.getAdcode().toString());
                    return cityVO;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
