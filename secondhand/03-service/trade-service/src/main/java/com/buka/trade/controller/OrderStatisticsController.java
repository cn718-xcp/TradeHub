// OrderStatisticsController.java
package com.buka.trade.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.AfterSale;
import com.buka.common.pojo.entity.Order;
import com.buka.common.pojo.vo.OrderStatisticsVO;
import com.buka.common.pojo.vo.OrderTrendVO;
import com.buka.common.util.TrendDateHelper;
import com.buka.trade.mapper.AfterSaleMapper;
import com.buka.trade.mapper.OrderMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Tag(name = "订单统计接口")
@RestController
@RequestMapping("/order/statistics")
@RequiredArgsConstructor
public class OrderStatisticsController {
    private final OrderMapper orderMapper;
    private final AfterSaleMapper afterSaleMapper;

    /** 已支付及后续状态（计入交易额，排除待支付/已取消） */
    private static final List<Integer> PAID_ORDER_STATUSES = Arrays.asList(1, 2, 3, 5);

    @Operation(summary = "订单统计数据")
    @GetMapping
    public Result<OrderStatisticsVO> getOrderStatistics() {
        OrderStatisticsVO vo = new OrderStatisticsVO();
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

        // 总订单数
        vo.setTotalOrders(orderMapper.selectCount(null));
        // 今日订单数
        vo.setTodayOrders(orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().between(Order::getCreateTime, todayStart, todayEnd)
        ));
        // 总交易额（已支付、待发货、已发货、已完成、售后中）
        List<Order> paidOrders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>().in(Order::getStatus, PAID_ORDER_STATUSES)
        );
        BigDecimal totalAmount = paidOrders.stream()
            .map(Order::getPrice)
            .filter(price -> price != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalTransactionAmount(totalAmount);
        // 今日交易额（同上状态，按创建时间）
        List<Order> todayPaidOrders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .between(Order::getCreateTime, todayStart, todayEnd)
                .in(Order::getStatus, PAID_ORDER_STATUSES)
        );
        BigDecimal todayAmount = todayPaidOrders.stream()
            .map(Order::getPrice)
            .filter(price -> price != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodayTransactionAmount(todayAmount);
        // 待付款订单数（status=0）
        vo.setPendingPaymentOrders(orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0)
        ));
        // 待发货订单数（status=1）
        vo.setPendingDeliveryOrders(orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1)
        ));
        // 已完成订单数（status=3）
        vo.setCompletedOrders(orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)
        ));
        // 待仲裁售后：商家拒绝(status=2)，或 arbitrate_status 为申请/仲裁中
        vo.setPendingArbitrationAfterSales(afterSaleMapper.selectCount(
            new LambdaQueryWrapper<AfterSale>().and(w -> w
                .eq(AfterSale::getStatus, 2)
                .or()
                .in(AfterSale::getArbitrateStatus, 1, 2))
        ));
        return Result.success(vo);
    }

    @Operation(summary = "订单与交易额趋势（近 N 日）")
    @GetMapping("/trend")
    public Result<OrderTrendVO> getOrderTrend(@RequestParam(defaultValue = "7") int days) {
        OrderTrendVO vo = new OrderTrendVO();
        List<String> dates = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();
        List<BigDecimal> transactionAmounts = new ArrayList<>();
        TrendDateHelper.forEachDay(days, (day, label) -> {
            dates.add(label);
            LocalDateTime start = TrendDateHelper.dayStart(day);
            LocalDateTime end = TrendDateHelper.dayEnd(day);
            orderCounts.add(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().between(Order::getCreateTime, start, end)
            ));
            List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                    .between(Order::getCreateTime, start, end)
                    .in(Order::getStatus, PAID_ORDER_STATUSES)
            );
            BigDecimal amount = paidOrders.stream()
                .map(Order::getPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            transactionAmounts.add(amount);
        });
        vo.setDates(dates);
        vo.setOrderCounts(orderCounts);
        vo.setTransactionAmounts(transactionAmounts);
        return Result.success(vo);
    }
}