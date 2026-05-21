package com.buka.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.pojo.dto.AfterSaleApplyDTO;
import com.buka.common.pojo.dto.SellerProcessAfterSaleDTO;
import com.buka.common.pojo.entity.AfterSale;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.mapper.AfterSaleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 售后服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AfterSaleService extends ServiceImpl<AfterSaleMapper, AfterSale> {

    private final OrderService orderService;

    /**
     * 申请售后
     * @param applyDTO 售后申请DTO
     * @param buyerId 买家ID
     * @return 售后申请ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long applyAfterSale(AfterSaleApplyDTO applyDTO, Long buyerId) {
        // 1. 查询订单信息
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, applyDTO.getOrderNo())
        );
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 权限校验：只能为自己的订单申请售后
        if (!order.getBuyerId().equals(buyerId)) {
            throw new RuntimeException("无权为此订单申请售后");
        }
        
        // 3. 状态校验：只有已支付、已发货、已完成的订单可以申请售后
        if (order.getStatus() != 1 && order.getStatus() != 2 && order.getStatus() != 3) {
            throw new RuntimeException("当前订单状态不允许申请售后，订单状态: " + order.getStatus());
        }
        
        // 4. 检查是否已有进行中的售后申请
        Long existingCount = this.count(
            new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getOrderNo, applyDTO.getOrderNo())
                .in(AfterSale::getStatus, 0, 1, 3) // 待处理、商家同意、买家已退货
        );
        if (existingCount > 0) {
            throw new RuntimeException("该订单已有进行中的售后申请");
        }
        
        // 5. 校验退款金额
        if (applyDTO.getRefundAmount().compareTo(order.getPrice()) > 0) {
            throw new RuntimeException("退款金额不能超过订单金额");
        }
        if (applyDTO.getRefundAmount().doubleValue() <= 0) {
            throw new RuntimeException("退款金额必须大于0");
        }
        
        // 6. 创建售后申请
        AfterSale afterSale = new AfterSale();
        afterSale.setOrderNo(applyDTO.getOrderNo());
        afterSale.setBuyerId(buyerId);
        afterSale.setSellerId(order.getSellerId());
        afterSale.setProductId(order.getProductId());
        afterSale.setProductName(order.getProductName());
        afterSale.setProductImage(order.getProductImage());
        afterSale.setOrderPrice(order.getPrice());
        afterSale.setRefundAmount(applyDTO.getRefundAmount());
        afterSale.setType(applyDTO.getType());
        afterSale.setReason(applyDTO.getReason());
        afterSale.setDescription(applyDTO.getDescription());
        afterSale.setEvidenceImages(applyDTO.getEvidenceImages());
        afterSale.setStatus(0); // 待处理
        
        this.save(afterSale);
        
        // 7. 更新订单状态为售后中
        order.setStatus(5);
        orderService.updateById(order);
        
        log.info("售后申请成功，售后ID: {}, 订单号: {}", afterSale.getId(), applyDTO.getOrderNo());
        
        return afterSale.getId();
    }

    /**
     * 查询售后详情
     * @param afterSaleId 售后ID
     * @param userId 用户ID（买家或卖家）
     * @return 售后详情
     */
    public AfterSale getAfterSaleDetail(Long afterSaleId, Long userId) {
        AfterSale afterSale = this.getById(afterSaleId);
        
        if (afterSale == null) {
            throw new RuntimeException("售后申请不存在");
        }
        
        // 权限校验：只能查看自己相关的售后申请
        if (!afterSale.getBuyerId().equals(userId) && !afterSale.getSellerId().equals(userId)) {
            throw new RuntimeException("无权查看此售后申请");
        }
        
        return afterSale;
    }

    /**
     * 根据订单号查询售后详情
     * @param orderNo 订单号
     * @param userId 用户ID
     * @return 售后详情
     */
    public AfterSale getAfterSaleByOrderNo(String orderNo, Long userId) {
        AfterSale afterSale = this.getOne(
            new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getOrderNo, orderNo)
        );
        
        if (afterSale == null) {
            throw new RuntimeException("未找到该订单的售后申请");
        }
        
        // 权限校验
        if (!afterSale.getBuyerId().equals(userId) && !afterSale.getSellerId().equals(userId)) {
            throw new RuntimeException("无权查看此售后申请");
        }
        
        return afterSale;
    }

    /**
     * 卖家处理售后申请（同意/拒绝）
     * @param afterSaleId 售后ID
     * @param processDTO 处理结果DTO
     * @param sellerId 卖家ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void sellerProcessAfterSale(Long afterSaleId, SellerProcessAfterSaleDTO processDTO, Long sellerId) {
        // 1. 查询售后申请
        AfterSale afterSale = this.getById(afterSaleId);
        if (afterSale == null) {
            throw new RuntimeException("售后申请不存在");
        }
        
        // 2. 权限校验：只能由卖家处理
        if (!afterSale.getSellerId().equals(sellerId)) {
            throw new RuntimeException("无权处理此售后申请");
        }
        
        // 3. 状态校验：只有待处理的售后申请可以处理
        if (afterSale.getStatus() != 0) {
            throw new RuntimeException("当前售后状态不允许处理，当前状态: " + afterSale.getStatus());
        }
        
        // 4. 校验拒绝原因
        if (processDTO.getProcessResult() == 2 && 
            (processDTO.getRejectReason() == null || processDTO.getRejectReason().trim().isEmpty())) {
            throw new RuntimeException("拒绝售后时必须填写拒绝原因");
        }
        
        // 5. 更新售后状态
        afterSale.setHandleTime(LocalDateTime.now());
        
        if (processDTO.getProcessResult() == 1) {
            // 卖家同意
            afterSale.setStatus(1); // 商家同意
            log.info("卖家同意售后申请，售后ID: {}, 订单号: {}", afterSaleId, afterSale.getOrderNo());
            
            // 如果是仅退款，直接完成退款
            if (afterSale.getType() == 1) {
                afterSale.setStatus(4); // 退款成功
                afterSale.setRefundTime(LocalDateTime.now());
                
                // 更新订单状态为已完成（退款后）
                Order order = orderService.getOne(
                    new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, afterSale.getOrderNo())
                );
                if (order != null) {
                    order.setStatus(3); // 已完成
                    orderService.updateById(order);
                }
                
                log.info("仅退款自动完成，售后ID: {}, 订单号: {}", afterSaleId, afterSale.getOrderNo());
            }
        } else if (processDTO.getProcessResult() == 2) {
            // 卖家拒绝，进入待管理员仲裁
            afterSale.setStatus(2); // 商家拒绝
            afterSale.setArbitrateStatus(1); // 申请仲裁
            afterSale.setRejectReason(processDTO.getRejectReason());
            
            // 更新订单状态回原状态（根据支付状态恢复）
            Order order = orderService.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, afterSale.getOrderNo())
            );
            if (order != null) {
                // 恢复到已支付待发货状态
                order.setStatus(1);
                orderService.updateById(order);
            }
            
            log.info("卖家拒绝售后申请，售后ID: {}, 订单号: {}, 拒绝原因: {}", 
                    afterSaleId, afterSale.getOrderNo(), processDTO.getRejectReason());
        } else {
            throw new RuntimeException("无效的处理结果");
        }
        
        this.updateById(afterSale);
    }

    /**
     * 管理端：待仲裁售后分页列表（商家已拒绝且未完成仲裁）
     */
    public Page<AfterSale> getPendingArbitrationPage(Integer pageNum, Integer pageSize) {
        Page<AfterSale> page = new Page<>(pageNum, pageSize);
        return this.page(page, new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getStatus, 2)
                .in(AfterSale::getArbitrateStatus, 1, 2)
                .orderByDesc(AfterSale::getCreateTime));
    }

    /**
     * 管理端：售后详情（无买卖家权限限制）
     */
    public AfterSale getAdminAfterSaleDetail(Long afterSaleId) {
        AfterSale afterSale = this.getById(afterSaleId);
        if (afterSale == null) {
            throw new RuntimeException("售后申请不存在");
        }
        return afterSale;
    }

    /**
     * 管理员仲裁售后纠纷
     * @param afterSaleId 售后ID
     * @param arbitrateResult 仲裁结果: 1-支持买家 2-支持卖家
     * @param arbitrateReason 仲裁原因
     * @param adminId 管理员ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminArbitrateAfterSale(Long afterSaleId, Integer arbitrateResult, 
                                        String arbitrateReason, Long adminId) {
        // 1. 查询售后申请
        AfterSale afterSale = this.getById(afterSaleId);
        if (afterSale == null) {
            throw new RuntimeException("售后申请不存在");
        }
        
        // 2. 状态校验：只有商家拒绝的售后可以申请仲裁
        if (afterSale.getStatus() != 2) {
            throw new RuntimeException("当前售后状态不允许仲裁，只有商家拒绝的售后可以申请仲裁");
        }
        
        // 3. 校验仲裁结果
        if (arbitrateResult != 1 && arbitrateResult != 2) {
            throw new RuntimeException("无效的仲裁结果");
        }
        
        // 4. 更新仲裁信息
        afterSale.setArbitrateStatus(3); // 仲裁完成
        afterSale.setArbitrateResult(arbitrateResult);
        afterSale.setArbitrateReason(arbitrateReason);
        afterSale.setArbitratorId(adminId);
        afterSale.setArbitrateTime(LocalDateTime.now());
        
        // 5. 根据仲裁结果处理
        if (arbitrateResult == 1) {
            // 支持买家：执行退款
            afterSale.setStatus(4); // 退款成功
            afterSale.setRefundTime(LocalDateTime.now());
            
            // 更新订单状态为已完成（退款后）
            Order order = orderService.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, afterSale.getOrderNo())
            );
            if (order != null) {
                order.setStatus(3); // 已完成
                orderService.updateById(order);
            }
            
            log.info("管理员仲裁支持买家，售后ID: {}, 订单号: {}", afterSaleId, afterSale.getOrderNo());
        } else {
            // 支持卖家：维持拒绝决定
            afterSale.setStatus(2); // 保持商家拒绝状态
            
            // 更新订单状态回原状态
            Order order = orderService.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, afterSale.getOrderNo())
            );
            if (order != null) {
                order.setStatus(1); // 已支付待发货
                orderService.updateById(order);
            }
            
            log.info("管理员仲裁支持卖家，售后ID: {}, 订单号: {}", afterSaleId, afterSale.getOrderNo());
        }
        
        this.updateById(afterSale);
    }
}
