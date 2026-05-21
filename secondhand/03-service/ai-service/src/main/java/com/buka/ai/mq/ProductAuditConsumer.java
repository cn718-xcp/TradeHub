package com.buka.ai.mq;

import com.buka.ai.service.AIAuditService;
import com.buka.common.core.constant.MqTopicConstant;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductAuditConsumer {

    private final AIAuditService aiAuditService;

    @RabbitListener(queues = MqTopicConstant.QUEUE_PRODUCT_AUDIT)
    public void handleAudit(ProductAuditDTO dto, Channel channel,
                            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        try {
            log.info("收到审核任务，商品ID: {}", dto.getProductId());
            aiAuditService.auditProduct(dto);
            // 手动 ACK 确认
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理审核任务失败", e);
            // 异常处理：拒绝消息重回队列（或者进死信队列，这里简化处理）
            // channel.basicNack(deliveryTag, false, true); 
        }
    }
}