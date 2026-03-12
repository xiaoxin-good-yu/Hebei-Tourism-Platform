package com.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "travel-point-service")
public interface PointClient {

    @GetMapping("/travel/point/getUserPoints")
    Integer getUserPoints(@RequestParam("userId") Integer userId);
}
