package com.buka.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.admin.feign.TradeFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Order;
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
 * 管理员全平台订单管理
 */
@Tag(name = "管理员-订单管理接口")
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final TradeFeignClient tradeFeignClient;

    @Operation(summary = "全平台订单列表（分页+状态筛选）")
    @SaCheckLogin
    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态（可选）：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-售后中")
            @RequestParam(required = false) Integer status) {
        return tradeFeignClient.getAdminOrderList(pageNum, pageSize, status);
    }

    @Operation(summary = "订单详情")
    @SaCheckLogin
    @GetMapping("/{orderNo}")
    public Result<Order> getOrderDetail(
            @Parameter(description = "订单号", required = true)
            @PathVariable String orderNo) {
        return tradeFeignClient.getAdminOrderDetail(orderNo);
    }
}
