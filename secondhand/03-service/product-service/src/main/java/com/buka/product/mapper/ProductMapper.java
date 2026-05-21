package com.buka.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buka.common.pojo.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // 扣减库存
    int deductStockById(@Param("productId") Long productId, @Param("count") Integer count);
    // 回滚库存
    int rollbackStockById(@Param("productId") Long productId, @Param("count") Integer count);
}