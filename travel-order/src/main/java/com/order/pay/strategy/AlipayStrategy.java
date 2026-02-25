package com.order.pay.strategy;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.order.config.AlipayProperties;
import com.order.domain.po.TbOrder;
import com.order.domain.po.TbPayLog;
import com.order.service.TbOrderService;
import com.order.service.TbPayLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service("alipayStrategy")
public class AlipayStrategy implements PaymentStrategy {

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private AlipayProperties properties;

    @Autowired
    private TbOrderService orderService;

    @Autowired
    private TbPayLogService payLogService;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public String pay(TbOrder order) {
        // [模拟支付逻辑]：直接返回跳转到模拟支付页面的HTML
        // 注意：这里返回的是一个HTML片段，前端接收到后会将其放入DOM中
        // 我们返回一个立即执行跳转的脚本
        // 假设网关地址为 http://localhost:8081/travel/mock/pay/page
        // 为了适配前端代理，使用 /api/travel/mock/pay/page
        String mockPayUrl = "/api/travel/mock/pay/page?orderId=" + order.getId() + "&amount=" + order.getTotalFee() + "&payType=2";
        
        log.info("调用支付宝模拟支付，跳转至：{}", mockPayUrl);
        
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"></head>" +
               "<body>" +
               "<form id='mockPayForm' action='" + mockPayUrl + "' method='get'></form>" +
               "<script>window.location.href='" + mockPayUrl + "';</script>" +
               "</body></html>";
        
        /* 真实逻辑暂时注释
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(properties.getNotifyUrl());
        request.setReturnUrl(properties.getReturnUrl());
        
        // 构造业务参数 JSON
        String bizContent = "{" +
                "\"out_trade_no\":\"" + order.getId() + "\"," +
                "\"total_amount\":\"" + order.getTotalFee() + "\"," +
                "\"subject\":\"" + order.getTargetName() + "\"," +
                "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
                "}";
        request.setBizContent(bizContent);

        try {
            return alipayClient.pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            log.error("支付宝支付发起失败", e);
            throw new RuntimeException("支付宝支付异常");
        }
        */
    }

    @Override
    @Transactional
    public String notify(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }

        try {
            // 1. 验签
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    properties.getPublicKey(),
                    properties.getCharset(),
                    properties.getSignType()
            );

            if (signVerified) {
                // 2. 获取参数
                String outTradeNo = params.get("out_trade_no");
                String tradeNo = params.get("trade_no");
                String tradeStatus = params.get("trade_status");

                // 3. 校验状态
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    Long orderId = Long.parseLong(outTradeNo);
                    
                    // 4. 分布式锁，防止并发回调导致数据不一致
                    String lockKey = "lock:order:" + orderId;
                    RLock lock = redissonClient.getLock(lockKey);
                    
                    try {
                        // 尝试获取锁，等待10秒，锁定10秒
                        if (lock.tryLock(10, 10, TimeUnit.SECONDS)) {
                            // 5. 幂等性校验：查询订单状态
                            TbOrder order = orderService.getById(orderId);
                            if (order == null) {
                                return "fail";
                            }
                            if (order.getStatus() == 2) { // 已支付
                                return "success";
                            }

                            // 6. 更新订单状态
                            order.setStatus(2); // 已支付
                            order.setPayType(2); // 支付宝
                            order.setPayTime(LocalDateTime.now());
                            order.setTradeNo(tradeNo);
                            orderService.updateById(order);

                            // 7. 更新支付流水
                            LambdaUpdateWrapper<TbPayLog> logWrapper = new LambdaUpdateWrapper<>();
                            logWrapper.eq(TbPayLog::getOrderId, orderId)
                                    .set(TbPayLog::getTradeState, 1) // 支付成功
                                    .set(TbPayLog::getPayTime, LocalDateTime.now())
                                    .set(TbPayLog::getTradeNo, tradeNo);
                            payLogService.update(logWrapper);
                            
                            log.info("支付宝支付回调成功，订单号：{}", outTradeNo);
                            return "success";
                        }
                    } catch (InterruptedException e) {
                        log.error("获取锁被中断", e);
                        return "fail";
                    } finally {
                        if (lock.isHeldByCurrentThread()) {
                            lock.unlock();
                        }
                    }
                }
            } else {
                log.error("支付宝验签失败");
                return "fail";
            }
        } catch (AlipayApiException e) {
            log.error("支付宝回调异常", e);
            return "fail";
        }
        return "fail";
    }
}
