package com.buka.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Order;
import com.buka.common.pojo.entity.Product;
import com.buka.trade.feign.ProductClient;
import com.buka.trade.mapper.OrderMapper;
import com.buka.trade.config.MQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    private final ProductClient productClient;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ORDER_PREFIX = "ORDER:INFO:";
    private static final String ORDER_LIST_PREFIX = "ORDER:LIST:";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 创建订单（优化版：新订单号生成策略 + 异常处理）
     */
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long productId, Long buyerId) {
        // 1. 幂等性检查 (防止重复点击，这里简化，实际用Redis锁)
        // 2. 远程调用：扣减库存
        Result<Boolean> deductResult = productClient.deductStock(productId, 1);
        
        // 检查返回结果是否为空或失败
        if (deductResult == null || deductResult.getData() == null || !Boolean.TRUE.equals(deductResult.getData())) {
            String errorMsg = deductResult != null ? deductResult.getMsg() : "Feign调用失败";
            throw new RuntimeException("扣减库存失败: " + errorMsg);
        }

        // 3. 获取商品信息（用于设置 sellerId 和价格快照）
        Result<Product> productResult = productClient.getProductDetail(productId);
        if (productResult == null || productResult.getData() == null) {
            throw new RuntimeException("商品不存在，ID: " + productId);
        }
        Product product = productResult.getData();

        // 4. 生成订单号（时间戳 + 随机数 + 用户ID）
        String orderNo = generateOrderNo(buyerId);
        
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId()); // 设置卖家ID
        order.setProductId(productId);
        order.setProductName(product.getTitle()); // 商品名称快照
        order.setProductImage(product.getCoverImage()); // 商品图片快照
        order.setPrice(product.getPrice()); // 商品价格快照
        order.setStatus(0); // 待支付
        save(order);

        // 5. 发送延迟消息 (15分钟后检查是否支付)
        rabbitTemplate.convertAndSend(MQConfig.ORDER_EXCHANGE, MQConfig.ORDER_ROUTING_KEY, orderNo);

        // 6. 放入 Redis (显示前五条)
        String listKey = ORDER_LIST_PREFIX + buyerId;
        redisTemplate.opsForList().leftPush(listKey, orderNo);
        redisTemplate.opsForList().trim(listKey, 0, 4); // 只保留前5个
//        redisTemplate.expire(listKey, 1, TimeUnit.HOURS);

        return orderNo;
    }

    /**
     * 生成订单号：时间戳 + 随机数 + 用户ID后两位
     */
    private String generateOrderNo(Long buyerId) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String randomNum = String.format("%04d", new Random().nextInt(10000));
        String userIdSuffix = String.format("%02d", buyerId % 100);
        return timestamp + randomNum + userIdSuffix;
    }

    /**
     * 支付成功逻辑
     */
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(String orderNo) {
        // 幂等性检查
        String redisKey = "MQ:PAY:" + orderNo;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            return; // 已经处理过
        }

        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null || order.getStatus() != 0) return;

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        updateById(order);

        // 标记已处理
        redisTemplate.opsForValue().set(redisKey, "1", 24, TimeUnit.HOURS);
    }

    /**
     * 获取用户最近5个订单号
     */
    public List<Object> getTop5Orders(Long userId) {
        return redisTemplate.opsForList().range(ORDER_LIST_PREFIX + userId, 0, 4);
    }

    /**
     * 查询订单详情（买家或卖家均可查看）
     */
    public Order getOrderDetail(String orderNo, Long userId) {
        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new RuntimeException("无权查看此订单");
        }
        return order;
    }

    /**
     * 分页查询买家订单列表（我买到的）
     */
    public Page<Order> getOrderList(Long buyerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, buyerId);
        
        // 如果指定了状态，则按状态筛选
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Order::getCreateTime);
        
        return this.page(page, wrapper);
    }

    /**
     * 管理端：分页查询全平台订单
     */
    public Page<Order> getAdminOrderList(Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 管理端：查询订单详情（不做买卖家权限校验）
     */
    public Order getAdminOrderDetail(String orderNo) {
        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    /**
     * 分页查询卖家订单列表（我卖出的）
     */
    public Page<Order> getSellerOrderList(Long sellerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, sellerId);

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        return this.page(page, wrapper);
    }

    /**
     * 取消订单（用户主动取消）
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo, Long buyerId) {
        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 权限校验
        if (!order.getBuyerId().equals(buyerId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 只有待支付的订单可以取消
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        // 1. 更新订单状态为已取消
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        updateById(order);
        
        // 2. 回滚库存（带异常处理）
        try {
            Result<Boolean> rollbackResult = productClient.rollbackStock(order.getProductId(), 1);
            if (rollbackResult == null || !Boolean.TRUE.equals(rollbackResult.getData())) {
                log.error("库存回滚失败，订单号: {}, 商品ID: {}, 错误信息: {}", 
                    orderNo, order.getProductId(), 
                    rollbackResult != null ? rollbackResult.getMsg() : "Feign调用失败");
                // TODO: 发送补偿消息或记录到异常表，稍后重试
                throw new RuntimeException("库存回滚失败，请联系客服");
            }
            log.info("订单取消成功，库存已回滚，订单号: {}", orderNo);
        } catch (Exception e) {
            log.error("库存回滚异常，订单号: {}, 商品ID: {}", orderNo, order.getProductId(), e);
            throw new RuntimeException("库存回滚失败: " + e.getMessage());
        }
    }

    /**
     * 卖家发货
     * @param orderNo 订单号
     * @param sellerId 卖家ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(String orderNo, Long sellerId) {
        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 权限校验：只能由卖家发货
        if (!order.getSellerId().equals(sellerId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 只有已支付待发货的订单可以发货
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不允许发货，当前状态: " + order.getStatus());
        }
        
        // 校验物流信息是否已录入
        if (order.getLogisticsNo() == null || order.getLogisticsNo().isEmpty() ||
            order.getLogisticsCompany() == null || order.getLogisticsCompany().isEmpty()) {
            throw new RuntimeException("请先录入物流信息后再发货");
        }
        
        // 更新订单状态为已发货
        order.setStatus(2);
        order.setDeliveryTime(LocalDateTime.now());
        updateById(order);
        
        log.info("订单发货成功，订单号: {}", orderNo);
    }

    /**
     * 买家确认收货，触发资金结算
     * @param orderNo 订单号
     * @param buyerId 买家ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(String orderNo, Long buyerId) {
        Order order = getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 权限校验：只能由买家确认收货
        if (!order.getBuyerId().equals(buyerId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 只有已发货的订单可以确认收货
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态不允许确认收货，当前状态: " + order.getStatus());
        }
        
        // 1. 更新订单状态为已完成
        order.setStatus(3);
        order.setFinishTime(LocalDateTime.now());
        updateById(order);
        
        // 2. 触发资金结算（打款给卖家）
        settlePayment(order);
        
        log.info("订单确认收货成功，资金已结算，订单号: {}", orderNo);
    }

    /**
     * 资金结算逻辑（简化版：实际应调用支付服务或钱包服务）
     * @param order 订单对象
     */
    private void settlePayment(Order order) {
        // TODO: 实际项目中应该调用支付服务或钱包服务进行资金划转
        // 这里只是记录日志，实际实现需要：
        // 1. 从平台担保账户扣款
        // 2. 打入卖家钱包账户
        // 3. 扣除平台手续费（如果有）
        // 4. 记录交易流水
        
        log.info("资金结算：订单号={}, 金额={}, 卖家ID={}", 
            order.getOrderNo(), order.getPrice(), order.getSellerId());
        
        // 示例：调用钱包服务（需要创建WalletClient）
        // walletClient.transferToSeller(order.getSellerId(), order.getPrice(), order.getOrderNo());
    }
}