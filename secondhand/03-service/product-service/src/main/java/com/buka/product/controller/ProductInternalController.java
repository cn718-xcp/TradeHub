package com.buka.product.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.buka.common.pojo.dto.ProductPriceDTO;
import com.buka.common.pojo.entity.Product;
import com.buka.product.service.IAuditService;
import com.buka.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Tag(name = "商品内部接口")
@RestController
@RequestMapping("/product/internal")
@RequiredArgsConstructor
public class ProductInternalController {


    private final ProductService productService;
    private final IAuditService auditService;

    @Operation(summary = "扣减库存")
    @PostMapping("/deductStock")
    public Result<Boolean> deductStock(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long productId,
            @Parameter(description = "扣减数量", required = true, example = "1")
            @RequestParam Integer count) {
        boolean success = productService.deductStock(productId, count);
        return success ? Result.success(true) : Result.error("库存不足");
    }

    @Operation(summary = "回滚库存")
    @PostMapping("/rollbackStock")
    public Result<Boolean> rollbackStock(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long productId,
            @Parameter(description = "回滚数量", required = true, example = "1")
            @RequestParam Integer count) {
        productService.rollbackStock(productId, count);
        return Result.success(true);
    }

    @Operation(summary = "获取商品价格")
    @GetMapping("/getPrice")
    public Result<ProductPriceDTO> getProductPrice(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long productId) {
        Product product = productService.getById(productId);
        ProductPriceDTO dto = new ProductPriceDTO();
        dto.setTitle(product.getTitle());
        dto.setCoverImage(product.getCoverImage());
        dto.setPrice(product.getPrice());
        dto.setSellerId(product.getSellerId());
        return Result.success(dto);
    }

    @Operation(summary = "获取商品详情（内部接口）")
    @GetMapping("/detail")
    public Result<Product> getProductDetail(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long productId) {
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }


    @Operation(summary = "获取商品审核列表（管理端）")
    @GetMapping("/pending-list")
    public Result<Page<Product>> getPendingList(
            @Parameter(description = "页码", required = true, example = "1")
            @RequestParam Integer pageNum,
            @Parameter(description = "每页大小", required = true, example = "10")
            @RequestParam Integer pageSize,
            @Parameter(description = "审核状态：2-待人工 3-通过 4-拒绝，默认2")
            @RequestParam(required = false) Integer auditStatus) {
        return Result.success(productService.listByAuditStatus(pageNum, pageSize, auditStatus));
    }

    @Operation(summary = "审核商品")
    @PostMapping("/audit")
    public Result<Void> auditProduct(@RequestBody ProductAuditDTO dto) {
        auditService.auditProduct(dto);
        return Result.success();
    }

    @Operation(summary = "获取违规商品列表（已下架且审核拒绝的商品）")
    @GetMapping("/violation-list")
    public Result<Page<Product>> getViolationList(
            @Parameter(description = "页码", required = true, example = "1")
            @RequestParam Integer pageNum,
            @Parameter(description = "每页大小", required = true, example = "10")
            @RequestParam Integer pageSize) {
        Page<Product> page = productService.getViolationList(pageNum, pageSize);
        return Result.success(page);
    }
}