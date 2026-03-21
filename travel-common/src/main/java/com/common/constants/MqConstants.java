package com.common.constants;

public interface MqConstants {

    interface Exchange{
        /*评论*/
        String COMMENT_EXCHANGE = "comment.exchange";
        /*回复*/
        String REPLY_EXCHANGE = "reply.exchange";
        /*订单延迟*/
        String ORDER_DELAY_EXCHANGE = "order.delay.exchange";
    }

    interface Queue {
        /*评论*/
        String COMMENT_QUEUE = "comment.queue";
        /*回复*/
        String REPLY_QUEUE = "reply.queue";
        /*订单取消*/
        String ORDER_CANCEL_QUEUE = "order.cancel.queue";
    }

    interface Key{
        /*评论*/
        String COMMENT_KEY = "comment.key";
        /*回复*/
        String REPLY_KEY = "reply.key";
        /*订单取消*/
        String ORDER_CANCEL_KEY = "order.cancel.key";
    }
}
