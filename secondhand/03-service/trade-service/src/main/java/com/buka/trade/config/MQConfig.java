package com.buka.trade.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class MQConfig {

    // 1. 普通交换机和队列 (用于发送订单)
    public static final String ORDER_EXCHANGE = "order.direct";
    public static final String ORDER_QUEUE = "order.queue";
    public static final String ORDER_ROUTING_KEY = "order.create";

    // 2. 死信交换机和队列 (用于处理超时)
    public static final String DLX_EXCHANGE = "order.dlx.direct";
    public static final String DLX_QUEUE = "order.dlx.queue";
    public static final String DLX_ROUTING_KEY = "order.cancel";

    // 订单TTL (15分钟，演示用15秒)
    public static final int ORDER_TTL = 15 * 60 * 1000; 

    // --- 死信队列配置 ---
    @Bean
    public Queue dlxQueue() {
        return new Queue(DLX_QUEUE);
    }
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }
    @Bean
    public Binding dlxBinding() {
        return BindingBuilder.bind(dlxQueue()).to(dlxExchange()).with(DLX_ROUTING_KEY);
    }

    // --- 普通订单队列配置 (绑定死信) ---
    @Bean
    public Queue orderQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", DLX_EXCHANGE);
        args.put("x-dead-letter-routing-key", DLX_ROUTING_KEY);
        args.put("x-message-ttl", ORDER_TTL); // 消息过期时间
        return new Queue(ORDER_QUEUE, true, false, false, args);
    }
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }
    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(orderQueue()).to(orderExchange()).with(ORDER_ROUTING_KEY);
    }
}