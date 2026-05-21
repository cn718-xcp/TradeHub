package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 卖家处理售后DTO
 */
@Data
@Schema(description = "卖家处理售后请求参数")
public class SellerProcessAfterSaleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "处理结果不能为空")
    @Schema(description = "处理结果: 1-同意 2-拒绝", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer processResult;

    @Schema(description = "拒绝原因（当processResult=2时必填）", example = "商品已使用，不符合退货条件")
    private String rejectReason;
}
