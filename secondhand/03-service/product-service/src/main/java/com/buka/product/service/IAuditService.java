package com.buka.product.service;

import com.buka.common.pojo.dto.ProductAuditDTO;

public interface IAuditService {
    void auditProduct(ProductAuditDTO dto);
}