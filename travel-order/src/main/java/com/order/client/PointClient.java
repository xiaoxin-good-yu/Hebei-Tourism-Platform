package com.order.client;

import com.common.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "travel-point-service")
public interface PointClient {

    @PostMapping("/travel/point/deduct/order")
    R<Void> deductPointsForOrder(@RequestParam("userId") Integer userId, @RequestParam("amount") Integer amount, @RequestParam("orderId") Long orderId);

    @GetMapping("/travel/point/getUserPoints")
    Integer getUserPoints(@RequestParam("userId") Integer userId);

    @PostMapping("/travel/point/regression")
    void regressionPoints(@RequestParam("orderId") Long orderId);
}
