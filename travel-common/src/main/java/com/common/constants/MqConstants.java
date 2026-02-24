package com.common.constants;

public interface MqConstants {

    interface Exchange{
        /*评论*/
        String COMMENT_EXCHANGE = "comment.exchange";
        /*回复*/
        String REPLY_EXCHANGE = "reply.exchange";
    }

    interface Queue {
        /*评论*/
        String COMMENT_QUEUE = "comment.queue";
        /*回复*/
        String REPLY_QUEUE = "reply.queue";
    }

    interface Key{
        /*评论*/
        String COMMENT_KEY = "comment.key";
        /*回复*/
        String REPLY_KEY = "reply.key";
    }
}
