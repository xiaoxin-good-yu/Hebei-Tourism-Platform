package com.content.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "travel-point-service")
public interface PointClient {

    @GetMapping("/travel/point/checkTask")
    Boolean checkTask(@RequestParam("userId") Integer userId);
}
