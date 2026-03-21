package com.order.config;

import com.common.constants.MqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        // 使用 JSON 序列化
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        return template;
    }

    // 声明延时交换机 (需要 RabbitMQ 安装了 delayed_message_exchange 插件)
    @Bean
    public CustomExchange orderDelayExchange() {
        Map<String, Object> args = new HashMap<>();
        // 自定义交换机的类型为延时类型
        args.put("x-delayed-type", "direct");
        return new CustomExchange(MqConstants.Exchange.ORDER_DELAY_EXCHANGE, "x-delayed-message", true, false, args);
    }

    // 声明取消订单的队列
    @Bean
    public Queue orderCancelQueue() {
        return new Queue(MqConstants.Queue.ORDER_CANCEL_QUEUE, true);
    }

    // 将队列绑定到延时交换机
    @Bean
    public Binding orderCancelBinding() {
        return BindingBuilder.bind(orderCancelQueue())
                .to(orderDelayExchange())
                .with(MqConstants.Key.ORDER_CANCEL_KEY)
                .noargs();
    }
}