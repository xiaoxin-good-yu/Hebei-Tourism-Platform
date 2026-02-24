package com.content.config;

import com.common.properties.AliOssProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AliOssConfig {

    @Bean
    public AliOssProperties aliOssProperties() {
        return new AliOssProperties();
    }
}
