package com.buka.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.core.constant.MqTopicConstant;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.buka.common.pojo.entity.Product;
import com.buka.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.dev33.satoken.stp.StpUtil;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService extends ServiceImpl<ProductMapper, Product> {
    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    @Autowired
    private ExecutorService businessExecutor;
    // TODO:ai审核
//    @Autowired
//    private IAIAuditService aiAuditService;
    /**
     * 扣减库存 (核心原子操作)
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long productId, Integer count) {
        // 方式一：直接 SQL 操作 (推荐，性能好，利用数据库行锁)
        // SQL逻辑: update p_product set stock = stock - #{count} where id = #{id} and stock >= #{count}
        int affected = productMapper.deductStockById(productId, count);

        // 如果返回值 > 0，说明扣减成功
        if (affected > 0) {
            // 这里可以同步更新 Redis 缓存...
            return true;
        }
        return false;
    }

    /**
     * 回滚库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void rollbackStock(Long productId, Integer count) {
        productMapper.rollbackStockById(productId, count);
    }
    // 1. 发布商品
    @Transactional(rollbackFor = Exception.class)
    public Long publishProduct(Product product) {
        Long userId = StpUtil.getLoginIdAsLong(); // 获取当前登录用户ID
        
        product.setSellerId(userId);
        product.setStatus(0); // 状态：待审核
        product.setAuditStatus(0); 
        product.setViewCount(0);
        
        this.save(product);

//        // 2. 异步调用AI审核（结合MQ效果更好，这里用JUC演示）
//        CompletableFuture.runAsync(() -> {
//            String auditResult = "PASS";
////            aiAuditService.auditProduct(product.getId());TODO:模拟ai审核下
//            if ("".equals(auditResult)) {
//                product.setStatus(1); // 1=已上架
//            } else {
//                product.setStatus(2); // 2=审核失败
//            }
//            productMapper.updateById(product);
//        }, businessExecutor).exceptionally(e -> {
//            // 异常处理：记录日志，后续人工介入
//            System.err.println("AI审核异常：" + e.getMessage());
//            return null;
//        });
        ProductAuditDTO auditDTO = new ProductAuditDTO();
        auditDTO.setProductId(product.getId());
        auditDTO.setTitle(product.getTitle());
        auditDTO.setDescription(product.getDescription());
        rabbitTemplate.convertAndSend(
                MqTopicConstant.EXCHANGE_PRODUCT_AUDIT,
                MqTopicConstant.ROUTING_KEY_PRODUCT_AUDIT,
                auditDTO
        );
        
        return product.getId();
    }

    // 2. 模拟AI审核 (内部方法)
    public void processAiAudit(Long productId) {
        // 模拟AI逻辑：假设所有商品都合规，直接通过
        // 实际项目中这里调用 ai-service 的 Feign 接口
        Product product = new Product();
        product.setId(productId);
        product.setAuditStatus(3); // 3: 审核通过
        product.setStatus(1);      // 1: 直接上架 (简化流程)
        
        this.updateById(product);
        
        // TODO: 记录审核日志 p_audit_log
    }

    // 3. 搜索商品列表 (首页/搜索页)
    public List<Product> searchProducts(String keyword, Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已上架的
        wrapper.eq(Product::getStatus, 1);
        
        // 关键词模糊匹配
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getTitle, keyword);
        }
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        
        // 按时间倒序
        wrapper.orderByDesc(Product::getCreateTime);
        
        return this.list(wrapper);
    }

    // 4. 商品详情
    public Product getDetail(Long id) {
        // 增加浏览量：Redis原子性增长
        String key = "product:view:" + id;
        Long redisCount = redisTemplate.opsForValue().increment(key);
        
        // 从数据库获取商品信息
        Product product = this.getById(id);
        
        // 将Redis中的实时浏览量合并到商品对象中
        if (redisCount != null && product != null) {
            product.setViewCount(redisCount.intValue());
            
            // 异步同步回数据库（每10次浏览同步一次，减少数据库压力）
            if (redisCount % 10 == 0) {
                Product update = new Product();
                update.setId(id);
                update.setViewCount(redisCount.intValue());
                this.updateById(update);
            }
        }
        
        return product;
    }

    // 5. 上下架 (卖家操作)
    public void updateStatus(Long id, Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        Product product = this.getById(id);

        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + id);
        }

        if (!product.getSellerId().equals(userId)) {
            throw new RuntimeException("无权操作此商品");
        }

        // 上架：若曾被 AI/管理员驳回，须重新进入审核，不可直接上架
        if (status == 1) {
            Integer auditStatus = product.getAuditStatus();
            if (auditStatus != null && auditStatus == 0) {
                throw new RuntimeException("商品正在审核中，请耐心等待审核结果");
            }
            if (auditStatus != null && auditStatus == 2 && product.getStatus() != null && product.getStatus() == 0) {
                throw new RuntimeException("商品待人工复核，请耐心等待管理员处理");
            }
            if (isAuditRejected(product)) {
                resubmitForAiAudit(product);
                return;
            }
            if (auditStatus != null && auditStatus != 3 && auditStatus != 1) {
                throw new RuntimeException("商品未通过审核，无法直接上架");
            }
        }

        Product update = new Product();
        update.setId(id);
        update.setStatus(status); // 1 上架，2 下架
        this.updateById(update);
    }

    private boolean isAuditRejected(Product product) {
        Integer auditStatus = product.getAuditStatus();
        if (auditStatus == null) {
            return false;
        }
        if (auditStatus == 4) {
            return true;
        }
        // 历史数据：AI 曾直接把 auditStatus=2 当作驳回且已下架
        return auditStatus == 2 && product.getStatus() != null && product.getStatus() == 2;
    }

    private void sendProductAuditMessage(Product product) {
        ProductAuditDTO auditDTO = new ProductAuditDTO();
        auditDTO.setProductId(product.getId());
        auditDTO.setTitle(product.getTitle());
        auditDTO.setDescription(product.getDescription());
        rabbitTemplate.convertAndSend(
                MqTopicConstant.EXCHANGE_PRODUCT_AUDIT,
                MqTopicConstant.ROUTING_KEY_PRODUCT_AUDIT,
                auditDTO
        );
    }

    /** 驳回后重新提交 AI 审核（置为待审核，不发直接上架） */
    private void resubmitForAiAudit(Product product) {
        Product update = new Product();
        update.setId(product.getId());
        update.setStatus(0);
        update.setAuditStatus(0);
        update.setRejectReason(null);
        this.updateById(update);
        sendProductAuditMessage(product);
        log.info("商品重新提交AI审核，商品ID: {}", product.getId());
    }

    // 6. 编辑商品 (重新进入审核流程)
    public void editProduct(Product product) {
        Long userId = StpUtil.getLoginIdAsLong();
        Product dbProduct = this.getById(product.getId());

        if (dbProduct == null) {
            throw new RuntimeException("商品不存在，ID: " + product.getId());
        }

        if (!dbProduct.getSellerId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }

        product.setStatus(0);
        product.setAuditStatus(0);
        this.updateById(product);

        Product refreshed = this.getById(product.getId());
        sendProductAuditMessage(refreshed);
        log.info("商品编辑后重新提交AI审核，商品ID: {}", product.getId());
    }

    /**
     * 更新AI审核结果（由MQ消费者调用）
     * @param productId 商品ID
     * @param auditStatus 审核状态：1-通过 2-驳回
     * @param rejectReason 驳回原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAuditStatus(Long productId, Integer auditStatus, String rejectReason) {
        Product product = this.getById(productId);
        if (product == null) {
            log.warn("尝试更新审核状态，但商品不存在，ID: {}", productId);
            return;
        }
        
        Product update = new Product();
        update.setId(productId);

        // AI 回调 status：1-通过 2-驳回 0-异常转人工；持久化 auditStatus：3-通过 2-待人工 4-终局拒绝
        if (auditStatus == 1) {
            update.setAuditStatus(3);
            update.setStatus(1);
            update.setRejectReason(null);
            log.info("AI审核通过并自动上架，商品ID: {}", productId);
        } else if (auditStatus == 2 || auditStatus == 0) {
            update.setAuditStatus(2);
            update.setStatus(0);
            update.setRejectReason(rejectReason);
            log.info("AI审核未通过，转人工复核，商品ID: {}, 初筛意见: {}", productId, rejectReason);
        } else {
            update.setAuditStatus(auditStatus);
            log.info("商品审核状态变更，商品ID: {}, 状态: {}", productId, auditStatus);
        }

        this.updateById(update);
    }

    /**
     * 删除商品（逻辑删除）
     * @param productId 商品ID
     * @param userId 当前用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long productId, Long userId) {
        Product product = this.getById(productId);
        
        // 检查商品是否存在
        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + productId);
        }
        
        // 校验权限：只有卖家本人可以删除
        if (!product.getSellerId().equals(userId)) {
            throw new RuntimeException("无权操作此商品");
        }
        
        // 检查商品状态：已下架或待审核的商品才能删除
        if (product.getStatus() == 1) {
            throw new RuntimeException("请先下架商品后再删除");
        }
        
        // MyBatis Plus 会自动处理逻辑删除（设置 deleted=1）
        this.removeById(productId);
        log.info("商品逻辑删除成功，商品ID: {}, 用户ID: {}", productId, userId);
    }

    /**
     * 查询当前用户发布的商品列表
     * @param userId 用户ID
     * @param status 状态筛选（可选）：0-待审核 1-已上架 2-已下架 null-全部
     * @return 商品列表
     */
    public List<Product> getMyProducts(Long userId, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, userId);
        
        // 如果指定了状态，则按状态筛选
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Product::getCreateTime);
        
        return this.list(wrapper);
    }

    /**
     * 按分类查询商品
     * @param categoryId 分类ID
     * @return 商品列表（仅返回已上架的商品）
     */
    public List<Product> getProductsByCategory(Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId);
        wrapper.eq(Product::getStatus, 1); // 只查询已上架的
        wrapper.orderByDesc(Product::getCreateTime);
        
        return this.list(wrapper);
    }

    /**
     * 查询违规商品列表（已下架且审核拒绝的商品）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> getViolationList(Integer pageNum, Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 2); // 状态：已下架
        wrapper.eq(Product::getAuditStatus, 4); // 审核状态：拒绝
        wrapper.orderByDesc(Product::getUpdateTime); // 按更新时间倒序
        
        return this.page(page, wrapper);
    }

    /**
     * 按审核状态分页查询（管理端）
     * @param auditStatus 2-待人工 3-通过 4-拒绝，null 则查待人工
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> listByAuditStatus(
            Integer pageNum, Integer pageSize, Integer auditStatus) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        int statusFilter = auditStatus != null ? auditStatus : 2;
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getAuditStatus, statusFilter);
        wrapper.orderByDesc(Product::getUpdateTime);
        return this.page(page, wrapper);
    }
}