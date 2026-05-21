package com.buka.admin.controller;

import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Category;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理员-分类管理接口")
@RestController
@RequestMapping("/admin/category")
@RequiredArgsConstructor
public class CategoryAdminController {

    private final ProductFeignClient productFeignClient;

    @Operation(summary = "新增商品分类")
    @PostMapping
    public Result<Long> addCategory(@RequestBody Category category) {
        // 通过Feign调用product-service的分类新增接口
        return productFeignClient.addCategory(category);
    }

    @Operation(summary = "编辑商品分类")
    @PutMapping("/{id}")
    public Result<Void> updateCategory(
            @Parameter(description = "分类ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody Category category) {
        category.setId(id);
        return productFeignClient.updateCategory(category);
    }

    @Operation(summary = "删除商品分类")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID", required = true, example = "1")
            @PathVariable Long id) {
        return productFeignClient.deleteCategory(id);
    }
}
