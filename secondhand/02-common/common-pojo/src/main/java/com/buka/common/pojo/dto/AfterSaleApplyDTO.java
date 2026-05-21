package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 售后申请请求DTO
 */
@Data
@Schema(description = "售后申请请求参数")
public class AfterSaleApplyDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "订单号不能为空")
    @Schema(description = "订单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20240101120000123401")
    private String orderNo;

    @NotNull(message = "售后类型不能为空")
    @Schema(description = "售后类型: 1-仅退款 2-退货退款", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @NotNull(message = "退款金额不能为空")
    @Schema(description = "申请退款金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    private BigDecimal refundAmount;

    @NotBlank(message = "申请原因不能为空")
    @Schema(description = "申请原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "商品质量问题")
    private String reason;

    @Schema(description = "问题详细描述", example = "收到的商品有划痕，与描述不符")
    private String description;

    @Schema(description = "凭证图片URL，多个用逗号分隔", example = "https://xxx.com/img1.jpg,https://xxx.com/img2.jpg")
    private String evidenceImages;
}
