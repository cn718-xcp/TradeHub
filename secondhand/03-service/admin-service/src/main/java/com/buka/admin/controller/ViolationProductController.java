package com.buka.admin.controller;

import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员-违规商品管理接口")
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
public class ViolationProductController {

    private final ProductFeignClient productFeignClient;

    @Operation(summary = "查询违规商品列表（已下架且审核拒绝的商品）")
    @GetMapping("/violation-list")
    public Result<?> getViolationList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return productFeignClient.getViolationList(pageNum, pageSize);
    }
}
