package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 编辑收货地址DTO
 */
@Data
@Schema(description = "编辑收货地址请求参数")
public class UpdateAddressDTO {

    @Schema(description = "收货人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @Schema(description = "收货人手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotBlank(message = "收货人手机号不能为空")
    private String receiverPhone;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @NotBlank(message = "省份不能为空")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @NotBlank(message = "城市不能为空")
    private String city;

    @Schema(description = "区/县", requiredMode = Schema.RequiredMode.REQUIRED, example = "朝阳区")
    @NotBlank(message = "区/县不能为空")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "建国路100号")
    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

    @Schema(description = "是否设为默认地址: 0-否 1-是", example = "0")
    private Integer isDefault = 0;
}
