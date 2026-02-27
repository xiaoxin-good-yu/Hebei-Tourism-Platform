package com.common.constants;

public interface OrderConstants {

    interface ParamOrderStatus {
        Integer ORDER_STATUS_ALL = 0;
        Integer ORDER_STATUS_PENDING_PAYMENT = 1;
        Integer ORDER_STATUS_PENDING_USE = 2;
        Integer ORDER_STATUS_COMPLETED = 3;
        Integer ORDER_STATUS_CANCELED = 4;
    }

    interface OrderStatus {
        Integer ORDER_STATUS_PENDING_PAYMENT = 1;   // 待支付
        Integer ORDER_STATUS_PAID = 2;              // 已支付（待使用）
        Integer ORDER_STATUS_CANCELED = 3;          // 已取消
        Integer ORDER_STATUS_REFUNDING = 4;         // 退款中
        Integer ORDER_STATUS_REFUNDED = 5;          // 已退款
        Integer ORDER_STATUS_COMPLETED = 6;         // 已完成
    }
}
