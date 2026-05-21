package com.buka.admin.controller;

import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.ProductReport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理员-商品举报管理")
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
public class AdminProductReportController {

    private final ProductFeignClient productFeignClient;

    @Operation(summary = "查询待处理商品举报列表")
    @GetMapping("/report-list")
    public Result<List<ProductReport>> getReportList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return productFeignClient.getPendingProductReports(pageNum, pageSize);
    }

    @Operation(summary = "处理商品举报")
    @PostMapping("/report/audit")
    public Result<String> auditReport(@RequestBody ProductReport auditDTO) {
        return productFeignClient.auditProductReport(auditDTO);
    }
}
