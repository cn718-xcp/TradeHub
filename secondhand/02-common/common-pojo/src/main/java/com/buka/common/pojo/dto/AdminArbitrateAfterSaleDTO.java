package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理员仲裁售后DTO
 */
@Data
@Schema(description = "管理员仲裁售后请求参数")
public class AdminArbitrateAfterSaleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "售后ID不能为空")
    @Schema(description = "售后ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long afterSaleId;

    @NotNull(message = "仲裁结果不能为空")
    @Schema(description = "仲裁结果: 1-支持买家 2-支持卖家", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer arbitrateResult;

    @NotNull(message = "仲裁原因不能为空")
    @Schema(description = "仲裁原因说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "根据提供的证据，商品确实存在质量问题，支持买家退款申请")
    private String arbitrateReason;
}
