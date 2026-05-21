package com.buka.common.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "订单按日趋势")
public class OrderTrendVO {
    @Schema(description = "日期标签，如 05-20")
    private List<String> dates;

    @Schema(description = "每日新增订单数")
    private List<Long> orderCounts;

    @Schema(description = "每日交易额（已支付等状态）")
    private List<BigDecimal> transactionAmounts;
}
