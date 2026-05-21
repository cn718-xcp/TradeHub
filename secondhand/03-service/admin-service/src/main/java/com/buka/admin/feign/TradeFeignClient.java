package com.buka.admin.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.AfterSale;
import com.buka.common.pojo.entity.Order;
import com.buka.common.pojo.vo.OrderStatisticsVO;
import com.buka.common.pojo.vo.OrderTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Trade服务Feign客户端
 */
@FeignClient(name = "sh-trade")
public interface TradeFeignClient {
    @Operation(summary = "订单统计数据")
    @GetMapping("/order/statistics")
    Result<OrderStatisticsVO> getOrderStatistics();

    @GetMapping("/order/statistics/trend")
    Result<OrderTrendVO> getOrderTrend(@RequestParam(value = "days", defaultValue = "7") int days);

    @Operation(summary = "待仲裁售后列表")
    @GetMapping("/order/aftersale/admin/pending-list")
    Result<Page<AfterSale>> getPendingArbitrationAfterSales(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize);

    @Operation(summary = "售后详情（管理端）")
    @GetMapping("/order/aftersale/admin/{id}")
    Result<AfterSale> getAdminAfterSaleDetail(@PathVariable("id") Long id);

    @Operation(summary = "管理员仲裁售后纠纷")
    @PostMapping("/order/aftersale/admin/arbitrate")
    Result<Void> arbitrateAfterSale(
            @RequestParam("afterSaleId") Long afterSaleId,
            @RequestParam("arbitrateResult") Integer arbitrateResult,
            @RequestParam("arbitrateReason") String arbitrateReason,
            @RequestParam("adminId") Long adminId
    );

    @Operation(summary = "全平台订单列表")
    @GetMapping("/order/admin/list")
    Result<Page<Order>> getAdminOrderList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "status", required = false) Integer status);

    @Operation(summary = "订单详情（管理端）")
    @GetMapping("/order/admin/{orderNo}")
    Result<Order> getAdminOrderDetail(@PathVariable("orderNo") String orderNo);
}
