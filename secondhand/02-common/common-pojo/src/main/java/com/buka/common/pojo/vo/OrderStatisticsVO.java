// OrderStatisticsVO.java
package com.buka.common.pojo.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
@Data
@Schema(description = "订单统计VO")
public class OrderStatisticsVO {
    @Schema(description = "总订单数")
    private Long totalOrders;
    @Schema(description = "今日订单数")
    private Long todayOrders;
    @Schema(description = "总交易额")
    private BigDecimal totalTransactionAmount;
    @Schema(description = "今日交易额")
    private BigDecimal todayTransactionAmount;
    @Schema(description = "待付款订单数")
    private Long pendingPaymentOrders;
    @Schema(description = "待发货订单数")
    private Long pendingDeliveryOrders;
    @Schema(description = "已完成订单数")
    private Long completedOrders;
    @Schema(description = "待仲裁售后数")
    private Long pendingArbitrationAfterSales;
}