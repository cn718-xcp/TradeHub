package com.buka.product.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.buka.common.core.constant.MqTopicConstant;

@Configuration
public class RabbitMQConfig {

    // 1. AI审核请求队列（发送消息到AI服务）
    @Bean
    public Queue auditRequestQueue() {
        return new Queue(MqTopicConstant.QUEUE_PRODUCT_AUDIT, true);
    }
    
    @Bean
    public DirectExchange auditRequestExchange() {
        return new DirectExchange(MqTopicConstant.EXCHANGE_PRODUCT_AUDIT, true, false);
    }
    
    @Bean
    public Binding auditRequestBinding() {
        return BindingBuilder.bind(auditRequestQueue())
                .to(auditRequestExchange())
                .with(MqTopicConstant.ROUTING_KEY_PRODUCT_AUDIT);
    }

    // 2. 审核结果队列（接收AI服务的审核结果）
    @Bean
    public Queue auditResultQueue() {
        return new Queue(MqTopicConstant.QUEUE_AUDIT_RESULT, true);
    }
    
    @Bean
    public DirectExchange auditResultExchange() {
        return new DirectExchange(MqTopicConstant.EXCHANGE_AUDIT_RESULT, true, false);
    }
    
    @Bean
    public Binding auditResultBinding() {
        return BindingBuilder.bind(auditResultQueue())
                .to(auditResultExchange())
                .with(MqTopicConstant.ROUTING_KEY_AUDIT_RESULT);
    }

    // 3. JSON消息转换器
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
