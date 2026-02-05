package com.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@Data
@Component
@ConfigurationProperties(prefix = "auth.path")
public class AuthConfig {

    private Set<String> excludePath;
    
    private Set<String> adminPaths;
    
    private Set<String> userPaths;
}
