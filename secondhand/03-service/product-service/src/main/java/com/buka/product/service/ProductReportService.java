package com.buka.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.core.exception.BusinessException;
import com.buka.common.pojo.dto.ProductReportDTO;
import com.buka.common.pojo.entity.Product;
import com.buka.common.pojo.entity.ProductReport;
import com.buka.product.mapper.ProductMapper;
import com.buka.product.mapper.ProductReportMapper;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductReportService extends ServiceImpl<ProductReportMapper, ProductReport> {
    
    private final ProductMapper productMapper;

    /**
     * 提交商品举报
     * @param dto 举报信息
     * @return 举报ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long submitReport(ProductReportDTO dto) {
        // 1. 校验商品是否存在
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 2. 获取当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 3. 不能举报自己的商品
        if (product.getSellerId().equals(userId)) {
            throw new BusinessException("不能举报自己的商品");
        }
        
        // 4. 检查是否已经举报过（同一用户对同一商品只能举报一次）
        long count = this.lambdaQuery()
                .eq(ProductReport::getProductId, dto.getProductId())
                .eq(ProductReport::getReporterId, userId)
                .count();
        if (count > 0) {
            throw new BusinessException("您已经举报过该商品，请勿重复举报");
        }
        
        // 5. 创建举报记录
        ProductReport report = new ProductReport();
        report.setProductId(dto.getProductId());
        report.setReporterId(userId);
        report.setReportType(dto.getReportType());
        report.setReason(dto.getReason());
        report.setImages(dto.getImages());
        report.setStatus(0); // 待处理
        
        this.save(report);
        
        log.info("商品举报成功，举报ID: {}, 商品ID: {}, 举报人ID: {}", 
                report.getId(), dto.getProductId(), userId);
        
        return report.getId();
    }

    /**
     * 管理员查询待处理商品举报列表
     */
    public List<ProductReport> listPendingReports(Integer pageNum, Integer pageSize) {
        Page<ProductReport> page = new Page<>(pageNum, pageSize);
        this.page(
                page,
                new LambdaQueryWrapper<ProductReport>()
                        .eq(ProductReport::getStatus, 0)
                        .orderByDesc(ProductReport::getCreateTime));
        enrichProductTitles(page.getRecords());
        return page.getRecords();
    }

    /**
     * 管理员处理商品举报
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditReport(ProductReport auditDTO, Long handlerId) {
        ProductReport report = this.getById(auditDTO.getId());
        if (report == null) {
            throw new BusinessException("举报记录不存在");
        }
        if (report.getStatus() != null && report.getStatus() != 0) {
            throw new BusinessException("该举报已处理");
        }

        report.setStatus(auditDTO.getStatus());
        report.setHandleResult(auditDTO.getHandleResult());
        report.setHandlerId(handlerId);
        report.setHandleTime(LocalDateTime.now());
        this.updateById(report);

        // 通过举报：下架商品并标记审核拒绝
        if (Objects.equals(auditDTO.getStatus(), 2)) {
            Product product = productMapper.selectById(report.getProductId());
            if (product != null) {
                Product update = new Product();
                update.setId(product.getId());
                update.setStatus(2);
                update.setAuditStatus(4);
                String reason = auditDTO.getHandleResult();
                if (reason == null || reason.isBlank()) {
                    reason = report.getReason();
                }
                update.setRejectReason(reason);
                productMapper.updateById(update);
            }
        }

        log.info("商品举报已处理，举报ID: {}, 状态: {}, 处理人: {}", report.getId(), auditDTO.getStatus(), handlerId);
    }

    private void enrichProductTitles(List<ProductReport> reports) {
        if (reports == null || reports.isEmpty()) {
            return;
        }
        List<Long> productIds = reports.stream()
                .map(ProductReport::getProductId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (productIds.isEmpty()) {
            return;
        }
        Map<Long, String> titleById = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Product::getTitle, (a, b) -> a));
        for (ProductReport report : reports) {
            if (report.getProductId() != null) {
                report.setProductTitle(titleById.get(report.getProductId()));
            }
        }
    }
}
