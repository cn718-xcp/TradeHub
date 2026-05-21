package com.buka.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.buka.common.pojo.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    
    /**
     * 查询所有启用的分类列表（按排序值排序）
     * @return 分类列表
     */
    List<Category> getAllEnabledCategories();
    
    /**
     * 新增分类
     * @param category 分类信息
     * @return 分类ID
     */
    Long addCategory(Category category);
    
    /**
     * 更新分类
     * @param category 分类信息
     */
    void updateCategory(Category category);
    
    /**
     * 删除分类（逻辑删除）
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}
