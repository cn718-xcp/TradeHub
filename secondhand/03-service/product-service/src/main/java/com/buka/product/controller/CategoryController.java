package com.buka.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Category;
import com.buka.common.pojo.entity.Product;
import com.buka.product.service.CategoryService;
import com.buka.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品分类接口")
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @Operation(summary = "查询所有商品分类（仅启用的）")
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryService.getAllEnabledCategories();
        return Result.success(list);
    }

    @Operation(summary = "新增商品分类（管理员）")
    @PostMapping("/admin/add")
    public Result<Long> addCategory(@RequestBody Category category) {
        Long id = categoryService.addCategory(category);
        return Result.success(id);
    }

    @Operation(summary = "更新商品分类（管理员）")
    @PutMapping("/admin/update")
    public Result<Void> updateCategory(@RequestBody Category category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    @Operation(summary = "删除商品分类（管理员）")
    @DeleteMapping("/admin/delete/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID", required = true, example = "1")
            @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
