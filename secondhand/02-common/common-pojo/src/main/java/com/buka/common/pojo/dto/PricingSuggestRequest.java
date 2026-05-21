package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "AI定价建议请求DTO")
public class PricingSuggestRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "二手iPhone 13 Pro 128G")
    private String title;

    @Schema(description = "商品描述", example = "95新，无划痕，电池健康度90%，配件齐全")
    private String description;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "数码电子/手机")
    private String categoryName;

    @Schema(description = "原价（购买时的价格）", example = "7999.00")
    private BigDecimal originalPrice;

    @Schema(description = "新旧程度描述", example = "95新")
    private String condition;

    @Schema(description = "所在地区", example = "北京市朝阳区")
    private String location;

    @Schema(description = "卖家期望售价（可选，用于参考）", example = "5500.00")
    private BigDecimal expectedPrice;
}
