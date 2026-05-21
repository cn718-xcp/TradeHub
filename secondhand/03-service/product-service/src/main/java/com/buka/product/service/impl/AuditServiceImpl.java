package com.buka.product.service.impl;

import com.buka.common.core.exception.BusinessException;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.buka.common.pojo.entity.Product;
import com.buka.product.mapper.ProductMapper;
import com.buka.product.service.IAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements IAuditService {

    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditProduct(ProductAuditDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        Integer auditStatus = product.getAuditStatus();
        boolean pendingManual = auditStatus != null && auditStatus == 2
                && product.getStatus() != null && product.getStatus() == 0;
        if (!pendingManual) {
            throw new BusinessException("当前商品不在人工复核队列，无法审核");
        }

        Product update = new Product();
        update.setId(dto.getProductId());
        if (dto.getAuditStatus() == 1) {
            update.setAuditStatus(3);
            update.setStatus(1);
            update.setRejectReason(null);
        } else {
            if (dto.getRejectReason() == null || dto.getRejectReason().isBlank()) {
                throw new BusinessException("驳回原因不能为空");
            }
            update.setAuditStatus(4);
            update.setStatus(2);
            update.setRejectReason(dto.getRejectReason());
        }
        productMapper.updateById(update);
    }
}
