package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "AI定价建议响应DTO")
public class PricingSuggestResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "建议售价", example = "5200.00")
    private BigDecimal suggestedPrice;

    @Schema(description = "建议价格区间-最低价", example = "4800.00")
    private BigDecimal minPrice;

    @Schema(description = "建议价格区间-最高价", example = "5600.00")
    private BigDecimal maxPrice;

    @Schema(description = "定价理由说明", example = "根据市场行情，该商品95新且配件齐全，建议售价在4800-5600元之间")
    private String reasoning;

    @Schema(description = "市场热度评估：1-冷门 2-一般 3-热门 4-非常热门", example = "3")
    private Integer marketDemand;

    @Schema(description = "快速出售建议价格（低于此价格可快速成交）", example = "4500.00")
    private BigDecimal quickSalePrice;
}
