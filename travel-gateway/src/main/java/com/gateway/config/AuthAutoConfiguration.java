package com.gateway.config;

import com.gateway.util.AuthUtil;
import com.gateway.util.JwtSignerHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthAutoConfiguration {

    @Bean
    @ConditionalOnClass(DiscoveryClient.class)
    public JwtSignerHolder jwtSignerHolder(DiscoveryClient discoveryClient, @Value("${travel.auth.user-secret:}") String userSecret){
        return new JwtSignerHolder(discoveryClient, userSecret);
    }

    @Bean
    public AuthUtil authUtil(JwtSignerHolder jwtSignerHolder, AuthConfig authConfig){
        return new AuthUtil(jwtSignerHolder, authConfig);
    }
}
