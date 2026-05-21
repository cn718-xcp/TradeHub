package com.buka.admin.controller;

import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ProductAuditDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品审核接口")
@RestController
@RequestMapping("/admin/audit")
@RequiredArgsConstructor
public class ContentAuditController {

    private final ProductFeignClient productFeignClient;

    @Operation(summary = "获取商品审核列表")
    @GetMapping("/pending-list")
    public Result<?> getPendingList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "审核状态：2-待人工 3-通过 4-拒绝，默认2")
            @RequestParam(required = false) Integer auditStatus) {
        return productFeignClient.getPendingList(pageNum, pageSize, auditStatus);
    }

    @Operation(summary = "审核商品")
    @PostMapping("/product")
    public Result<Void> auditProduct(@RequestBody ProductAuditDTO dto) {
        return productFeignClient.auditProduct(dto);
    }
}