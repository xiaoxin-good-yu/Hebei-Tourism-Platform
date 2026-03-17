package com.content.config;

import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClientCustomizer restClientCustomizer() {
        return restClientBuilder -> {
            // 使用 SimpleClientHttpRequestFactory (基于 java.net.HttpURLConnection)
            // 它通常更稳定，不会受到 HTTP/2 连接问题的影响
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(60 * 1000); // 60秒连接超时
            requestFactory.setReadTimeout(120 * 1000);   // 120秒读取超时

            restClientBuilder.requestFactory(requestFactory);
        };
    }
}
