package com.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "travel.wechat")
public class WechatProperties {
    private String appId;
    private String mchId;
    private String mchKey;
    private String notifyUrl;
    private String keyPath; // P12 key file path
}
