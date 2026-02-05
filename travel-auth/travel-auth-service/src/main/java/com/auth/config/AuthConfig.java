package com.auth.config;

import com.auth.properties.AuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthConfig {

    @Bean
    public AuthProperties authProperties() {
        return new AuthProperties();
    }
}
