package com.buka.common.feign.fallback;

import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Category;
import com.buka.common.pojo.entity.ProductReport;
import com.buka.common.pojo.vo.CountTrendVO;
import com.buka.common.pojo.vo.ProductStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class ProductFeignClientFallback implements FallbackFactory<ProductFeignClient> {
    @Override
    public ProductFeignClient create(Throwable cause) {
        log.error("商品服务调用失败: {}", cause.getMessage());
        return new ProductFeignClient() {
            @Override
            public Result<Boolean> deductStock(Long productId, Integer count) {
                return Result.error("库存服务繁忙");
            }

            @Override
            public Result<Boolean> rollbackStock(Long productId, Integer count) {
                return Result.error("库存回滚服务繁忙");
            }

            @Override
            public Result<BigDecimal> getProductPrice(Long productId) {
                return Result.error("获取商品信息失败");
            }

            @Override
            public Result<Void> auditProduct(com.buka.common.pojo.dto.ProductAuditDTO dto) {
                return Result.error("审核服务繁忙");
            }

            @Override
            public Result<?> getPendingList(Integer pageNum, Integer pageSize, Integer auditStatus) {
                return Result.error("获取待审核列表失败");
            }

            @Override
            public Result<Long> addCategory(Category category) {
                return Result.error("分类服务繁忙");
            }

            @Override
            public Result<Void> updateCategory(Category category) {
                return Result.error("分类服务繁忙");
            }

            @Override
            public Result<Void> deleteCategory(Long id) {
                return Result.error("分类服务繁忙");
            }

            @Override
            public Result<?> getViolationList(Integer pageNum, Integer pageSize) {
                return Result.error("获取违规商品列表失败");
            }

            @Override
            public Result<List<ProductReport>> getPendingProductReports(Integer pageNum, Integer pageSize) {
                return Result.error("获取商品举报列表失败");
            }

            @Override
            public Result<String> auditProductReport(ProductReport auditDTO) {
                return Result.error("处理商品举报失败");
            }

            @Override
            public Result<ProductStatisticsVO> getProductStatistics() {
                return Result.error("获取商品统计数据失败");
            }

            @Override
            public Result<CountTrendVO> getProductTrend(int days) {
                return Result.error("获取商品趋势数据失败");
            }
        };
    }
}