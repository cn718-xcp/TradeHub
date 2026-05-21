package com.buka.trade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单管理内部接口（供 admin-service 通过 Feign 调用）
 */
@Tag(name = "订单管理-内部接口")
@RestController
@RequestMapping("/order/admin")
@RequiredArgsConstructor
public class OrderAdminController {

    private final OrderService orderService;

    @Operation(summary = "全平台订单列表（分页+状态筛选）")
    @GetMapping("/list")
    public Result<Page<Order>> getAdminOrderList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态（可选）")
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.getAdminOrderList(pageNum, pageSize, status));
    }

    @Operation(summary = "订单详情（管理端）")
    @GetMapping("/{orderNo}")
    public Result<Order> getAdminOrderDetail(
            @Parameter(description = "订单号", required = true)
            @PathVariable String orderNo) {
        return Result.success(orderService.getAdminOrderDetail(orderNo));
    }
}
