package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "商品价格DTO")
public class ProductPriceDTO {

    @Schema(description = "商品名称")
    private String title;

    @Schema(description = "封面图片")
    private String coverImage;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "卖家ID")
    private Long sellerId;
}
