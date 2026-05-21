package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新用户信息DTO（管理员用）
 */
@Data
@Schema(description = "更新用户信息DTO（管理员用）")
public class AdminUpdateUserDTO {

    @Schema(description = "用户昵称", example = "二手小管家")
    private String nickname;

    @Schema(description = "头像URL", example = "https://xxx.com/avatar.jpg")
    private String avatar;

    @Schema(description = "个人简介", example = "热爱二手交易，诚信卖家")
    private String introduction;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "身份证号", example = "110101199003074567")
    private String idCard;

    @Schema(description = "信用分", example = "100")
    private Integer creditScore;
}
