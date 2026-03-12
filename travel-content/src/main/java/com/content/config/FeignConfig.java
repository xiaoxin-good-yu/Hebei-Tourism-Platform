package com.content.config;

import com.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor userInfoRequestInterceptor() {
        return template -> {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String userInfo = request.getHeader("user-info");
                // 如果 Header 中有 user-info，则传递
                if (userInfo != null) {
                    template.header("user-info", userInfo);
                } else {
                    // 如果 Header 中没有，尝试从 UserContext 获取（作为兜底，比如异步线程调用时）
                    Integer userId = UserContext.getUser();
                    if (userId != null) {
                        template.header("user-info", userId.toString());
                    }
                }
            }
        };
    }
}
