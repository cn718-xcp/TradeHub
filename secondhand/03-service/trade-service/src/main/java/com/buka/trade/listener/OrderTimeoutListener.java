package com.buka.trade.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.config.MQConfig;
import com.buka.trade.feign.ProductClient;
import com.buka.trade.service.OrderService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderTimeoutListener {

    private final OrderService orderService;
    private final ProductClient productClient;

    @RabbitListener(queues = MQConfig.DLX_QUEUE)
    public void handleOrderTimeout(String orderNo, Channel channel, 
                                    @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        try {
            log.info("收到死信消息，订单超时: {}", orderNo);
            Order order = orderService.getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
            
            if (order != null && order.getStatus() == 0) {
                // 1. 取消订单
                order.setStatus(4);
                orderService.updateById(order);
                
                // 2. 回滚库存（带异常处理）
                try {
                    Result<Boolean> rollbackResult = productClient.rollbackStock(order.getProductId(), 1);
                    if (rollbackResult == null || !Boolean.TRUE.equals(rollbackResult.getData())) {
                        log.error("库存回滚失败，订单号: {}, 商品ID: {}, 错误信息: {}", 
                            orderNo, order.getProductId(), 
                            rollbackResult != null ? rollbackResult.getMsg() : "Feign调用失败");
                        // 拒绝消息，不重新入队，记录到异常表稍后补偿
                        channel.basicNack(tag, false, false);
                        return;
                    }
                    log.info("订单已取消，库存已回滚: {}", orderNo);
                } catch (Exception e) {
                    log.error("库存回滚异常，订单号: {}, 商品ID: {}", orderNo, order.getProductId(), e);
                    // 拒绝消息，不重新入队
                    channel.basicNack(tag, false, false);
                    return;
                }
            }
            
            // 手动ACK确认消息处理成功
            channel.basicAck(tag, false);
            
        } catch (IOException e) {
            log.error("消息处理异常，订单号: {}", orderNo, e);
        }
    }
}