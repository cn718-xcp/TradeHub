package com.buka.trade.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.AfterSaleApplyDTO;
import com.buka.common.pojo.dto.LogisticsInputDTO;
import com.buka.common.pojo.dto.SellerProcessAfterSaleDTO;
import com.buka.common.pojo.entity.AfterSale;
import com.buka.common.pojo.entity.LogisticsTrack;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.service.AfterSaleService;
import com.buka.trade.service.LogisticsService;
import com.buka.trade.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AfterSaleService afterSaleService;
    private final LogisticsService logisticsService;

    @Operation(summary = "创建订单")
    @SaCheckLogin
    @PostMapping("/create")
    public Result<String> createOrder(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @RequestParam Long productId) {
        // 从 Sa-Token 获取真实买家ID
        Long buyerId = StpUtil.getLoginIdAsLong();
        String orderNo = orderService.createOrder(productId, buyerId);
        return Result.success(orderNo);
    }

    @Operation(summary = "模拟支付回调")
    @PostMapping("/pay")
    public Result<Void> pay(
            @Parameter(description = "订单号", required = true, example = "ORD20240101000001")
            @RequestParam String orderNo) {
        orderService.paySuccess(orderNo);
        return Result.success();
    }

    @Operation(summary = "获取最近5个订单号")
    @GetMapping("/top5")
    @SaCheckLogin
    public Result<List<Object>> getTop5() {
        Long buyerId = StpUtil.getLoginIdAsLong();
        return Result.success(orderService.getTop5Orders(buyerId));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{orderNo}")
    @SaCheckLogin
    public Result<Order> getOrderDetail(
            @Parameter(description = "订单号", required = true, example = "ORD20240101000001")
            @PathVariable String orderNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        Order order = orderService.getOrderDetail(orderNo, userId);
        return Result.success(order);
    }

    @Operation(summary = "分页查询买家订单列表（我买到的）")
    @GetMapping("/list")
    @SaCheckLogin
    public Result<Page<Order>> getOrderList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态（可选）：0-待支付 1-已支付待发货 2-已发货 3-已完成 4-已取消 5-售后中")
            @RequestParam(required = false) Integer status) {
        Long buyerId = StpUtil.getLoginIdAsLong();
        Page<Order> page = orderService.getOrderList(buyerId, pageNum, pageSize, status);
        return Result.success(page);
    }

    @Operation(summary = "分页查询卖家订单列表（我卖出的）")
    @GetMapping("/seller/list")
    @SaCheckLogin
    public Result<Page<Order>> getSellerOrderList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态（可选）：0-待支付 1-已支付待发货 2-已发货 3-已完成 4-已取消 5-售后中")
            @RequestParam(required = false) Integer status) {
        Long sellerId = StpUtil.getLoginIdAsLong();
        Page<Order> page = orderService.getSellerOrderList(sellerId, pageNum, pageSize, status);
        return Result.success(page);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/cancel")
    @SaCheckLogin
    public Result<Void> cancelOrder(
            @Parameter(description = "订单号", required = true, example = "ORD20240101000001")
            @RequestParam String orderNo) {
        Long buyerId = StpUtil.getLoginIdAsLong();
        orderService.cancelOrder(orderNo, buyerId);
        return Result.success();
    }

    @Operation(summary = "卖家发货")
    @PutMapping("/deliver/{orderNo}")
    @SaCheckLogin
    public Result<Void> deliverOrder(
            @Parameter(description = "订单号", required = true, example = "20240101120000123401")
            @PathVariable String orderNo) {
        // 从 Sa-Token 获取当前登录用户ID（卖家）
        Long sellerId = StpUtil.getLoginIdAsLong();
        orderService.deliverOrder(orderNo, sellerId);
        return Result.success();
    }

    @Operation(summary = "买家确认收货")
    @PutMapping("/confirm/{orderNo}")
    @SaCheckLogin
    public Result<Void> confirmReceipt(
            @Parameter(description = "订单号", required = true, example = "20240101120000123401")
            @PathVariable String orderNo) {
        // 从 Sa-Token 获取当前登录用户ID（买家）
        Long buyerId = StpUtil.getLoginIdAsLong();
        orderService.confirmReceipt(orderNo, buyerId);
        return Result.success();
    }

    @Operation(summary = "申请售后")
    @PostMapping("/aftersale/apply")
    @SaCheckLogin
    public Result<Long> applyAfterSale(
            @Valid @RequestBody AfterSaleApplyDTO applyDTO) {
        // 从 Sa-Token 获取当前登录用户ID（买家）
        Long buyerId = StpUtil.getLoginIdAsLong();
        Long afterSaleId = afterSaleService.applyAfterSale(applyDTO, buyerId);
        return Result.success(afterSaleId);
    }

    @Operation(summary = "按订单号查询售后详情")
    @GetMapping("/aftersale/by-order/{orderNo}")
    @SaCheckLogin
    public Result<AfterSale> getAfterSaleByOrderNo(
            @Parameter(description = "订单号", required = true)
            @PathVariable String orderNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(afterSaleService.getAfterSaleByOrderNo(orderNo, userId));
    }

    @Operation(summary = "查询售后详情")
    @GetMapping("/aftersale/{id}")
    @SaCheckLogin
    public Result<AfterSale> getAfterSaleDetail(
            @Parameter(description = "售后ID", required = true, example = "1")
            @PathVariable Long id) {
        // 从 Sa-Token 获取当前登录用户ID（买家或卖家）
        Long userId = StpUtil.getLoginIdAsLong();
        AfterSale afterSale = afterSaleService.getAfterSaleDetail(id, userId);
        return Result.success(afterSale);
    }

    @Operation(summary = "卖家处理售后申请")
    @PutMapping("/aftersale/process/{id}")
    @SaCheckLogin
    public Result<Void> sellerProcessAfterSale(
            @Parameter(description = "售后ID", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody SellerProcessAfterSaleDTO processDTO) {
        // 从 Sa-Token 获取当前登录用户ID（卖家）
        Long sellerId = StpUtil.getLoginIdAsLong();
        afterSaleService.sellerProcessAfterSale(id, processDTO, sellerId);
        return Result.success();
    }

    @Operation(summary = "录入物流信息")
    @PutMapping("/logistics/{orderNo}")
    @SaCheckLogin
    public Result<Void> inputLogistics(
            @Parameter(description = "订单号", required = true, example = "20240101120000123401")
            @PathVariable String orderNo,
            @Valid @RequestBody LogisticsInputDTO logisticsDTO) {
        // 从 Sa-Token 获取当前登录用户ID（卖家）
        Long sellerId = StpUtil.getLoginIdAsLong();
        logisticsService.inputLogistics(orderNo, logisticsDTO, sellerId);
        return Result.success();
    }

    @Operation(summary = "查询物流轨迹")
    @GetMapping("/logistics/{orderNo}")
    @SaCheckLogin
    public Result<LogisticsTrack> getLogisticsTrack(
            @Parameter(description = "订单号", required = true, example = "20240101120000123401")
            @PathVariable String orderNo) {
        // 从 Sa-Token 获取当前登录用户ID（买家或卖家）
        Long userId = StpUtil.getLoginIdAsLong();
        LogisticsTrack track = logisticsService.getLogisticsTrack(orderNo, userId);
        return Result.success(track);
    }

    /**
     * 管理端：待仲裁售后列表（供 admin-service Feign 调用）
     */
    @GetMapping("/aftersale/admin/pending-list")
    public Result<Page<AfterSale>> getPendingArbitrationAfterSales(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(afterSaleService.getPendingArbitrationPage(pageNum, pageSize));
    }

    /**
     * 管理端：售后详情（供 admin-service Feign 调用）
     */
    @GetMapping("/aftersale/admin/{id}")
    public Result<AfterSale> getAdminAfterSaleDetail(@PathVariable Long id) {
        return Result.success(afterSaleService.getAdminAfterSaleDetail(id));
    }

    /**
     * 管理员仲裁售后内部接口（供admin-service调用）
     */
    @PostMapping("/aftersale/admin/arbitrate")
    public Result<Void> adminArbitrateAfterSale(
            @RequestParam Long afterSaleId,
            @RequestParam Integer arbitrateResult,
            @RequestParam String arbitrateReason,
            @RequestParam Long adminId) {
        afterSaleService.adminArbitrateAfterSale(afterSaleId, arbitrateResult, arbitrateReason, adminId);
        return Result.success();
    }
}