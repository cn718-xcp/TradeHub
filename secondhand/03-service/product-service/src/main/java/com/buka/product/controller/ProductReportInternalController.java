package com.buka.product.controller;

import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.ProductReport;
import com.buka.product.service.ProductReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品举报内部接口（管理端）")
@RestController
@RequestMapping("/product/internal/report")
@RequiredArgsConstructor
public class ProductReportInternalController {

    private final ProductReportService productReportService;

    @Operation(summary = "查询待处理商品举报列表")
    @GetMapping("/pending-list")
    public Result<List<ProductReport>> listPendingReports(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(productReportService.listPendingReports(pageNum, pageSize));
    }

    @Operation(summary = "处理商品举报")
    @PostMapping("/audit")
    public Result<String> auditReport(@RequestBody ProductReport auditDTO) {
        Long handlerId = auditDTO.getHandlerId();
        if (handlerId == null) {
            return Result.error("处理人ID不能为空");
        }
        productReportService.auditReport(auditDTO, handlerId);
        return Result.success("处理成功");
    }
}
