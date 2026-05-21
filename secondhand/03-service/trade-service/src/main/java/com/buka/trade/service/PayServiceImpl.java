package com.buka.trade.service;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.config.AlipayConfig;
import com.buka.trade.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 支付服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final AlipayClient alipayClient;
    private final AlipayConfig alipayConfig;
    private final OrderMapper orderMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public String createAlipayPayment(String orderNo) {
        // 1. 校验订单
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        Assert.notNull(order, "订单不存在");
        Assert.isTrue(order.getStatus() == 0, "订单状态异常，无法支付");

        // 2. 构建请求
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(alipayConfig.getReturnUrl());
        request.setNotifyUrl(alipayConfig.getNotifyUrl());

        // 3. 封装业务参数
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", orderNo); // 商户订单号
        bizContent.put("total_amount", order.getPrice().toString()); // 金额
        bizContent.put("subject", order.getProductName()); // 订单标题（使用商品名称）
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        
        request.setBizContent(bizContent.toString());

        try {
            // 4. 生成支付表单 (这是一个HTML字符串)
            log.info("生成支付宝支付表单，订单号: {}", orderNo);
            return alipayClient.pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            log.error("生成支付宝支付链接失败，订单号: {}", orderNo, e);
            throw new RuntimeException("生成支付链接失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleAlipayNotify(Map<String, String> params) {
        try {
            // 1. 验证签名 (非常重要，防止伪造请求)
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params, 
                    alipayConfig.getAlipayPublicKey(), 
                    alipayConfig.getCharset(), 
                    alipayConfig.getSignType()
            );

            if (!signVerified) {
                log.warn("支付宝回调签名验证失败");
                return "fail";
            }

            // 2. 提取参数
            String outTradeNo = params.get("out_trade_no"); // 你的订单号
            String tradeNo = params.get("trade_no"); // 支付宝交易号
            String tradeStatus = params.get("trade_status");

            log.info("收到支付宝回调，订单号: {}, 支付宝交易号: {}, 状态: {}", outTradeNo, tradeNo, tradeStatus);

            // 3. 幂等性检查 (防止重复回调)
            String redisKey = "alipay:notify:" + outTradeNo;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                log.info("订单已处理，重复回调: {}", outTradeNo);
                return "success";
            }

            // 4. 处理业务逻辑
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 查询订单
                Order order = orderMapper.selectOne(
                    new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, outTradeNo)
                );
                
                if (order != null && order.getStatus() == 0) {
                    // 更新订单状态
                    order.setStatus(1); // 1-已支付待发货
                    order.setAlipayTradeNo(tradeNo);
                    order.setPayTime(LocalDateTime.now());
                    orderMapper.updateById(order);
                    
                    // 标记已处理 (设置24小时过期)
                    redisTemplate.opsForValue().set(redisKey, "1", 24, TimeUnit.HOURS);
                    
                    log.info("订单支付成功，订单号: {}, 支付宝交易号: {}", outTradeNo, tradeNo);
                    
                    // TODO: 发送MQ消息通知其他服务（如库存扣减、通知卖家等）
                } else {
                    log.warn("订单状态异常或不存在，订单号: {}", outTradeNo);
                }
            }
            
            return "success"; // 必须返回 success 给支付宝，否则它会一直重试
        } catch (Exception e) {
            log.error("处理支付宝回调异常", e);
            return "fail";
        }
    }
}
