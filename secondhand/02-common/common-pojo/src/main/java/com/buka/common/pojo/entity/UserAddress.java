package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 用户收货地址实体
 * 对应数据库表：user_address
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("user_address")
@Schema(description = "用户收货地址实体")
public class UserAddress {

    @Schema(description = "地址ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @Schema(description = "收货人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String receiverName;

    @Schema(description = "收货人手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    private String receiverPhone;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    private String city;

    @Schema(description = "区/县", requiredMode = Schema.RequiredMode.REQUIRED, example = "朝阳区")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "建国路100号")
    private String detailAddress;

    @Schema(description = "是否默认地址: 0-否 1-是", example = "0")
    private Integer isDefault;

    @Schema(description = "创建时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "逻辑删除: 0-未删除 1-已删除", example = "0")
    @TableLogic
    private Integer deleted;
}

