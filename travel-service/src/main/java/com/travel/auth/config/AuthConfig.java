package com.travel.auth.config;

import com.travel.auth.properties.AuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthConfig {

    @Bean
    public AuthProperties authProperties() {
        return new AuthProperties();
    }
}
