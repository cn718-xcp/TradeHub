package com.buka.ai.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.buka.common.core.constant.MqTopicConstant;

@Configuration
public class RabbitMQConfig {

    // 1. 定义队列、交换机
    @Bean
    public Queue auditQueue() {
        return new Queue(MqTopicConstant.QUEUE_PRODUCT_AUDIT, true);
    }
    @Bean
    public DirectExchange auditExchange() {
        return new DirectExchange(MqTopicConstant.EXCHANGE_PRODUCT_AUDIT, true, false);
    }
    @Bean
    public Binding auditBinding() {
        return BindingBuilder.bind(auditQueue()).to(auditExchange()).with(MqTopicConstant.ROUTING_KEY_PRODUCT_AUDIT);
    }

    // 2. 结果队列
    @Bean
    public Queue resultQueue() {
        return new Queue(MqTopicConstant.QUEUE_AUDIT_RESULT, true);
    }
    @Bean
    public DirectExchange resultExchange() {
        return new DirectExchange(MqTopicConstant.EXCHANGE_AUDIT_RESULT, true, false);
    }
    @Bean
    public Binding resultBinding() {
        return BindingBuilder.bind(resultQueue()).to(resultExchange()).with(MqTopicConstant.ROUTING_KEY_AUDIT_RESULT);
    }

    // 3. JSON 消息转换器
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}