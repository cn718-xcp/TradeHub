package com.buka.common.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "管理端平台趋势（近 N 日）")
public class StatisticsTrendVO {
    @Schema(description = "日期标签，如 05-20")
    private List<String> dates;

    @Schema(description = "每日新增用户数")
    private List<Long> newUsers;

    @Schema(description = "每日新增商品数")
    private List<Long> newProducts;

    @Schema(description = "每日新增订单数")
    private List<Long> newOrders;

    @Schema(description = "每日交易额")
    private List<BigDecimal> transactionAmounts;
}
