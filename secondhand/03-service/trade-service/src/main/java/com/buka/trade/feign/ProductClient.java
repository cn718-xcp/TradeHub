package com.buka.trade.feign;

import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("sh-product") // 对应 Nacos 服务名
public interface ProductClient {

    // 扣减库存接口 (需要你在 product-service 先实现这个方法)
    // 假设返回 Result<Boolean>
    @PostMapping("/product/internal/deductStock")
    Result<Boolean> deductStock(@RequestParam("productId") Long productId, @RequestParam("count") Integer count);

    // 回滚库存接口
    @PostMapping("/product/internal/rollbackStock")
    Result<Boolean> rollbackStock(@RequestParam("productId") Long productId, @RequestParam("count") Integer count);

    // 获取商品详情（用于订单快照）
    @GetMapping("/product/internal/detail")
    Result<Product> getProductDetail(@RequestParam("productId") Long productId);
}