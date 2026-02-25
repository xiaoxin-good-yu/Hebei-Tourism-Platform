package com.order.pay.strategy;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.service.WxPayService;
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
import java.util.concurrent.TimeUnit;

@Slf4j
@Service("wechatStrategy")
public class WechatPayStrategy implements PaymentStrategy {

    @Autowired
    private WxPayService wxPayService;

    @Autowired
    private TbOrderService orderService;

    @Autowired
    private TbPayLogService payLogService;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public String pay(TbOrder order) {
        // [模拟支付逻辑]
        // 返回模拟支付页面的链接
        // 前端可以将此链接生成二维码，或者直接让用户点击
        // 假设网关端口为 8081
        String mockPayUrl = "http://localhost:8081/travel/mock/pay/page?orderId=" + order.getId() + "&amount=" + order.getTotalFee() + "&payType=1";
        log.info("调用微信模拟支付，URL：{}", mockPayUrl);
        return mockPayUrl;

        /* 真实逻辑暂时注释
        WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
        request.setBody(order.getTargetName());
        request.setOutTradeNo(String.valueOf(order.getId()));
        request.setTotalFee(order.getTotalFee().multiply(new java.math.BigDecimal(100)).intValue()); // 分
        request.setSpbillCreateIp("127.0.0.1");
        request.setTradeType("NATIVE");
        request.setProductId(String.valueOf(order.getId()));

        try {
            WxPayUnifiedOrderResult result = wxPayService.unifiedOrder(request);
            // 这里返回二维码链接 code_url
            return result.getCodeURL();
        } catch (WxPayException e) {
            log.error("微信支付下单失败", e);
            throw new RuntimeException("微信支付下单失败");
        }
        */
    }

    @Override
    @Transactional
    public String notify(HttpServletRequest request) {
        try {
            String xmlResult = new String(request.getInputStream().readAllBytes());
            WxPayOrderNotifyResult result = wxPayService.parseOrderNotifyResult(xmlResult);

            if ("SUCCESS".equals(result.getResultCode()) && "SUCCESS".equals(result.getReturnCode())) {
                Long orderId = Long.parseLong(result.getOutTradeNo());
                String transactionId = result.getTransactionId();

                String lockKey = "lock:order:" + orderId;
                RLock lock = redissonClient.getLock(lockKey);
                
                try {
                    if (lock.tryLock(10, 10, TimeUnit.SECONDS)) {
                        // 幂等性校验
                        TbOrder order = orderService.getById(orderId);
                        if (order != null && order.getStatus() == 2) {
                            return WxPayNotifyResponse.success("OK");
                        }

                        // 更新订单状态
                        order.setStatus(2);
                        order.setPayType(1); // 微信
                        order.setPayTime(LocalDateTime.now());
                        order.setTradeNo(transactionId);
                        orderService.updateById(order);

                        // 更新支付流水
                        LambdaUpdateWrapper<TbPayLog> logWrapper = new LambdaUpdateWrapper<>();
                        logWrapper.eq(TbPayLog::getOrderId, orderId)
                                .set(TbPayLog::getTradeState, 1)
                                .set(TbPayLog::getPayTime, LocalDateTime.now())
                                .set(TbPayLog::getTradeNo, transactionId);
                        payLogService.update(logWrapper);

                        return WxPayNotifyResponse.success("OK");
                    }
                } catch (InterruptedException e) {
                    log.error("获取锁被中断", e);
                    return WxPayNotifyResponse.fail("FAIL");
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        } catch (Exception e) {
            log.error("微信支付回调异常", e);
            return WxPayNotifyResponse.fail("FAIL");
        }
        return WxPayNotifyResponse.fail("FAIL");
    }
}
