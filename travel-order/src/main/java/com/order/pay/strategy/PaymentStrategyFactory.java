package com.order.pay.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentStrategyFactory {

    @Autowired
    private Map<String, PaymentStrategy> strategyMap;

    public PaymentStrategy getStrategy(Integer payType) {
        if (payType == 1) {
            return strategyMap.get("wechatStrategy");
        } else if (payType == 2) {
            return strategyMap.get("alipayStrategy");
        }
        throw new IllegalArgumentException("Unsupported pay type: " + payType);
    }
}
