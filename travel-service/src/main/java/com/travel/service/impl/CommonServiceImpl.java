package com.travel.service.impl;

import com.common.utils.JsonUtils;
import com.pojo.vo.WebIpVO;
import com.travel.service.CommonService;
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
    public String getCity() {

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
                WebIpVO webIpVO = JsonUtils.fromJson(result, WebIpVO.class);

                if (webIpVO != null && webIpVO.getStatus() == 1) {
                    return webIpVO.getCity();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
