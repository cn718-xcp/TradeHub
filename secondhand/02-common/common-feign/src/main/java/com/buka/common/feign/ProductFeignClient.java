package com.buka.common.feign;

import com.buka.common.feign.fallback.ProductFeignClientFallback;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.buka.common.pojo.entity.Category;
import com.buka.common.pojo.entity.ProductReport;
import com.buka.common.pojo.vo.CountTrendVO;
import com.buka.common.pojo.vo.ProductStatisticsVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务远程调用接口
 */
@FeignClient(value = "sh-product", fallbackFactory = ProductFeignClientFallback.class)
public interface ProductFeignClient {

    // ==================== 库存管理 ====================
    
    /**
     * 扣减库存
     * @param productId 商品ID
     * @param count 扣减数量
     * @return 是否成功
     */
    @PostMapping("/product/internal/deductStock")
    Result<Boolean> deductStock(@RequestParam("productId") Long productId, @RequestParam("count") Integer count);

    /**
     * 回滚库存
     */
    @PostMapping("/product/internal/rollbackStock")
    Result<Boolean> rollbackStock(@RequestParam("productId") Long productId, @RequestParam("count") Integer count);

    /**
     * 获取商品信息（用于订单快照）
     */
    @GetMapping("/product/internal/getPrice")
    Result<BigDecimal> getProductPrice(@RequestParam("productId") Long productId);

    // ==================== 商品审核（人工审核）====================
    
    /**
     * 审核商品
     */
    @PostMapping("/product/internal/audit")
    Result<Void> auditProduct(@RequestBody ProductAuditDTO dto);

    /**
     * 获取待审核商品列表
     */
    @GetMapping("/product/internal/pending-list")
    Result<?> getPendingList(@RequestParam("pageNum") Integer pageNum,
                              @RequestParam("pageSize") Integer pageSize,
                              @RequestParam(value = "auditStatus", required = false) Integer auditStatus);

    // ==================== 分类管理 ====================

    /**
     * 新增分类
     */
    @PostMapping("/category/admin/add")
    Result<Long> addCategory(@RequestBody Category category);

    /**
     * 更新分类
     */
    @PutMapping("/category/admin/update")
    Result<Void> updateCategory(@RequestBody Category category);

    /**
     * 删除分类
     */
    @DeleteMapping("/category/admin/delete/{id}")
    Result<Void> deleteCategory(@PathVariable("id") Long id);

    /**
     * 获取违规商品列表（已下架且审核拒绝的商品）
     */
    @GetMapping("/product/internal/violation-list")
    Result<?> getViolationList(@RequestParam("pageNum") Integer pageNum,
                                      @RequestParam("pageSize") Integer pageSize);

    /**
     * 查询待处理商品举报列表
     */
    @GetMapping("/product/internal/report/pending-list")
    Result<List<ProductReport>> getPendingProductReports(@RequestParam("pageNum") Integer pageNum,
                                                         @RequestParam("pageSize") Integer pageSize);

    /**
     * 处理商品举报
     */
    @PostMapping("/product/internal/report/audit")
    Result<String> auditProductReport(@RequestBody ProductReport auditDTO);

    // ==================== 统计数据 ====================

    /**
     * 获取商品统计数据
     */
    @GetMapping("/product/statistics")
    Result<ProductStatisticsVO> getProductStatistics();

    @GetMapping("/product/statistics/trend")
    Result<CountTrendVO> getProductTrend(@RequestParam(value = "days", defaultValue = "7") int days);
}