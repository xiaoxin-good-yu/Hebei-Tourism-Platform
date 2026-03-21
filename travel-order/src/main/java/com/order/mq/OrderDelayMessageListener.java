package com.order.mq;

import com.common.constants.MqConstants;
import com.common.constants.OrderConstants;
import com.order.domain.po.TbOrder;
import com.order.service.TbOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Slf4j
public class OrderDelayMessageListener {

    @Autowired
    private TbOrderService orderService;

    /**
     * 监听订单延时取消队列
     * 接收到消息说明订单已经超过了指定的时间（如10分钟）未支付
     */
    @RabbitListener(queues = MqConstants.Queue.ORDER_CANCEL_QUEUE)
    public void handleOrderCancelMessage(String orderIdStr) {
        // 去除字符串两端的空白字符和引号
        String cleanedOrderId = orderIdStr.trim().replaceAll("^\"|\"$", "");
        Long orderId = Long.valueOf(cleanedOrderId);
        log.info("接收到订单延时取消消息，准备检查并取消订单: {}", orderId);
        try {
            // 1. 查询订单当前状态
            TbOrder order = orderService.getById(orderId);
            if (order == null) {
                log.warn("订单不存在，忽略取消操作: {}", orderId);
                return;
            }

            // 2. 检查订单状态，如果仍然是"待支付"状态，则执行取消逻辑
            if (Objects.equals(order.getStatus(), OrderConstants.OrderStatus.ORDER_STATUS_PENDING_PAYMENT)) {
                log.info("订单仍未支付，执行自动取消逻辑: {}", orderId);
                // cancel 方法内部会处理恢复库存和更新订单状态的逻辑
                orderService.cancel(orderId);
                log.info("订单自动取消成功: {}", orderId);
            } else {
                log.info("订单状态已改变 (当前状态:{})，无需自动取消: {}", order.getStatus(), orderId);
            }
        } catch (Exception e) {
            log.error("处理订单延时取消消息失败，订单号: {}", orderId, e);
        }
    }
}