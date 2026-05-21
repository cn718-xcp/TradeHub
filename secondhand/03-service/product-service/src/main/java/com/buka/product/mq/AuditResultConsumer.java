package com.buka.product.mq;

import com.buka.common.core.constant.MqTopicConstant;
import com.buka.common.pojo.dto.AuditResultDTO;
import com.buka.product.service.ProductService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * AI审核结果消费者
 * 接收AI服务返回的审核结果，更新商品状态
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditResultConsumer {

    private final ProductService productService;

    @RabbitListener(queues = MqTopicConstant.QUEUE_AUDIT_RESULT)
    public void handleAuditResult(AuditResultDTO result, Channel channel,
                                  @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        try {
            log.info("收到AI审核结果，商品ID: {}, 审核状态: {}, 驳回原因: {}", 
                    result.getProductId(), result.getStatus(), result.getRejectReason());
            
            // 更新数据库商品状态
            productService.updateAuditStatus(
                    result.getProductId(), 
                    result.getStatus(), 
                    result.getRejectReason()
            );
            
            // 手动ACK确认消息已处理，，，，只要业务逻辑走完，无论结果如何，都手动 ACK 确认消息已消费
            channel.basicAck(deliveryTag, false);
            log.info("商品审核结果处理成功，商品ID: {}", result.getProductId());
            
        } catch (Exception e) {
            log.error("处理AI审核结果失败，商品ID: {}", result.getProductId(), e);
            try {
                // 异常处理：拒绝消息并重新入队（可根据业务需求决定是否重试）
                channel.basicNack(deliveryTag, false, true);
            } catch (Exception ex) {
                log.error("消息NACK失败", ex);
            }
        }
    }
}
