package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 用户信息实体
 * 对应数据库表：user_info
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("user_info")
@Schema(description = "用户信息实体（扩展信息表）")
public class UserInfo {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联用户账号ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @Schema(description = "用户昵称", example = "二手小管家")
    private String nickname;

    @Schema(description = "头像URL", example = "https://xxx.com/avatar.jpg")
    private String avatar;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "身份证号", example = "110101199003074567")
    private String idCard;

    @Schema(description = "信用分（默认100）", example = "100")
    private Integer creditScore;

    @Schema(description = "个人简介", example = "热爱二手交易，诚信卖家")
    private String introduction;

    @Schema(description = "创建时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}