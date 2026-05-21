package com.buka.product.controller;


import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ProductReportDTO;
import com.buka.common.pojo.entity.Product;
import com.buka.product.service.ProductReportService;
import com.buka.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductReportService productReportService;

    @Operation(summary = "发布商品")
    @SaCheckLogin
    @PostMapping
    public Result<Long> publish(@RequestBody Product product) {
        Long id = productService.publishProduct(product);
        return Result.success(id);
    }

    @Operation(summary = "搜索/列表查询")
    @GetMapping("/list")
    public Result<List<Product>> list(
            @Parameter(description = "搜索关键词", example = "iPhone")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "分类ID", example = "1")
            @RequestParam(required = false) Long categoryId) {
        List<Product> list = productService.searchProducts(keyword, categoryId);
        return Result.success(list);
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<Product> detail(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long id) {
        return Result.success(productService.getDetail(id));
    }

    @Operation(summary = "上架/下架")
    @SaCheckLogin
    @PutMapping("/status")
    public Result<Void> updateStatus(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long id,
            @Parameter(description = "状态：1-已上架 2-已下架", required = true, example = "1")
            @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.success();
    }
    
    @Operation(summary = "编辑商品")
    @SaCheckLogin
    @PutMapping
    public Result<Void> edit(@RequestBody Product product) {
        productService.editProduct(product);
        return Result.success();
    }


//    @Operation(summary = "扣减库存")
//    @PostMapping("/deductStock")
//    public Result<Boolean> deductStock(@RequestParam Long productId, @RequestParam Integer count) {
//        boolean success = productService.deductStock(productId, count);
//        return success ? Result.success(true) : Result.error("库存不足");
//    }
//
//    @Operation(summary = "回滚库存")
//    @PostMapping("/rollbackStock")
//    public Result<Boolean> rollbackStock(@RequestParam Long productId, @RequestParam Integer count) {
//        productService.rollbackStock(productId, count);
//        return Result.success(true);
//    }

    @Operation(summary = "删除商品（逻辑删除）")
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        productService.deleteProduct(id, userId);
        return Result.success();
    }

    @Operation(summary = "我发布的商品")
    @SaCheckLogin
    @GetMapping("/my")
    public Result<List<Product>> getMyProducts(
            @Parameter(description = "状态筛选：0-待审核 1-已上架 2-已下架，不传则查询全部", example = "1")
            @RequestParam(required = false) Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Product> list = productService.getMyProducts(userId, status);
        return Result.success(list);
    }

    @Operation(summary = "按分类查询商品")
    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getByCategory(
            @Parameter(description = "分类ID", required = true, example = "1")
            @PathVariable Long categoryId) {
        List<Product> list = productService.getProductsByCategory(categoryId);
        return Result.success(list);
    }

    @Operation(summary = "商品举报")
    @SaCheckLogin
    @PostMapping("/report")
    public Result<Long> reportProduct(@Valid @RequestBody ProductReportDTO dto) {
        Long reportId = productReportService.submitReport(dto);
        return Result.success(reportId);
    }
}