package com.buka.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.core.exception.BusinessException;
import com.buka.common.pojo.entity.Category;
import com.buka.product.mapper.CategoryMapper;
import com.buka.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> getAllEnabledCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1); // 只查询启用的分类
        wrapper.orderByAsc(Category::getSortOrder); // 按排序值升序
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCategory(Category category) {
        // 校验分类名称不能为空
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        
        // 如果未设置父分类ID，默认为0（一级分类）
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        
        // 如果未设置层级，根据父分类ID判断
        if (category.getLevel() == null) {
            category.setLevel(category.getParentId() == 0 ? 1 : 2);
        }
        
        // 如果未设置排序值，默认为0
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        
        // 如果未设置状态，默认为启用
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        
        this.save(category);
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(Category category) {
        // 校验分类是否存在
        Category existCategory = this.getById(category.getId());
        if (existCategory == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 校验分类名称不能为空
        if (category.getName() != null && category.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        
        this.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        // 校验分类是否存在
        Category category = this.getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查是否有子分类
        long childCount = this.lambdaQuery()
                .eq(Category::getParentId, id)
                .count();
        if (childCount > 0) {
            throw new BusinessException("该分类下存在子分类，无法删除");
        }
        
        // 逻辑删除
        this.removeById(id);
    }
}
