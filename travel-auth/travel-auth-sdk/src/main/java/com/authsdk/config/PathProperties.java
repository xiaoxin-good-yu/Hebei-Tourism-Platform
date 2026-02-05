package com.authsdk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "travel.auth.path")
public class PathProperties {

    private List<String> excludePath;
}
