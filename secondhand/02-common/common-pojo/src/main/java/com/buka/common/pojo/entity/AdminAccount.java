package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 管理员账号实体
 * 对应数据库表：admin_account
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("admin_account")
@Schema(description = "管理员账号实体")
public class AdminAccount {

    @Schema(description = "管理员ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户名（唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "admin")
    private String username;

    @Schema(description = "密码（加密存储）", example = "admin123")
    private String password;

    @Schema(description = "真实姓名", example = "系统管理员")
    private String realName;

    @Schema(description = "手机号", example = "13800000000")
    private String phone;

    @Schema(description = "邮箱", example = "admin@secondhand.com")
    private String email;

    @Schema(description = "状态：1-正常 0-禁用", example = "1")
    private Integer status;

    @Schema(description = "角色：SUPER_ADMIN-超级管理员 ADMIN-普通管理员", example = "SUPER_ADMIN")
    private String role;

    @Schema(description = "最后登录时间", example = "2024-01-01 12:00:00")
    private LocalDateTime lastLoginTime;

    @Schema(description = "最后登录IP", example = "192.168.1.1")
    private String lastLoginIp;

    @Schema(description = "创建时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "逻辑删除：0-未删除 1-已删除", example = "0")
    @TableLogic
    private Integer deleted;
}
