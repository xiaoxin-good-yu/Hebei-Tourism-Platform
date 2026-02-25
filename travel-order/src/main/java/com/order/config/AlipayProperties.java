package com.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "travel.alipay")
public class AlipayProperties {
    private String appId;
    private String privateKey;
    private String publicKey;
    private String gatewayUrl = "https://openapi.alipay.com/gateway.do";
    private String charset = "UTF-8";
    private String format = "json";
    private String signType = "RSA2";
    private String notifyUrl;
    private String returnUrl;
}
