package com.remark.config;

import com.common.constants.MqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DirectConfiguration {

    @Bean
    public DirectExchange commentExchange() {
        return new DirectExchange(MqConstants.Exchange.COMMENT_EXCHANGE);
    }

    @Bean
    public Queue commentQueue() {
        return new Queue(MqConstants.Queue.COMMENT_QUEUE);
    }

    @Bean
    public Binding commentBinding(Queue commentQueue, DirectExchange commentExchange) {
        return BindingBuilder.bind(commentQueue).to(commentExchange).with(MqConstants.Key.COMMENT_KEY);
    }

    @Bean
    public DirectExchange replyExchange() {
        return new DirectExchange(MqConstants.Exchange.REPLY_EXCHANGE);
    }

    @Bean
    public Queue replyQueue() {
        return new Queue(MqConstants.Queue.REPLY_QUEUE);
    }

    @Bean
    public Binding replyBinding(Queue replyQueue, DirectExchange replyExchange) {
        return BindingBuilder.bind(replyQueue).to(replyExchange).with(MqConstants.Key.REPLY_KEY);
    }
}
