package com.order.pay.strategy;

import com.order.domain.po.TbOrder;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 支付策略接口
 * 策略模式：定义支付算法族，分别封装起来，让它们之间可以互相替换
 */
public interface PaymentStrategy {

    /**
     * 发起支付
     * @param order 订单信息
     * @return 支付参数（HTML Form 或 二维码链接）
     */
    String pay(TbOrder order);

    /**
     * 处理支付回调
     * @param request 回调请求
     * @return 处理结果（SUCCESS/FAIL）
     */
    String notify(HttpServletRequest request);
}
