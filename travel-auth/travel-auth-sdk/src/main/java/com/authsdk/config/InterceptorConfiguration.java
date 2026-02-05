package com.authsdk.config;

import cn.hutool.core.collection.CollectionUtil;
import com.authsdk.interceptor.LoginAuthInterceptor;
import com.authsdk.interceptor.UserInfoInterceptor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(PathProperties.class)
public class InterceptorConfiguration implements WebMvcConfigurer {

    private final PathProperties pathProperties;

    public InterceptorConfiguration(PathProperties pathProperties) {
        this.pathProperties = pathProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加用户信息拦截器
        registry.addInterceptor(new UserInfoInterceptor()).order(0);
        // 添加登录拦截器
        InterceptorRegistration registration = registry.addInterceptor(new LoginAuthInterceptor()).order(1);
        // 添加路径白名单
        if (CollectionUtil.isNotEmpty(pathProperties.getExcludePath())) {
            registration.excludePathPatterns(pathProperties.getExcludePath());
        }
    }
}
