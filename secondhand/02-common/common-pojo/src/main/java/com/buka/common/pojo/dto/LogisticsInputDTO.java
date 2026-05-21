package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 物流信息录入DTO
 */
@Data
@Schema(description = "物流信息录入请求参数")
public class LogisticsInputDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "物流单号不能为空")
    @Schema(description = "物流单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "SF1234567890")
    private String logisticsNo;

    @NotBlank(message = "物流公司不能为空")
    @Schema(description = "物流公司名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "顺丰速运")
    private String logisticsCompany;
}
