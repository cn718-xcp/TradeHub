package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 用户账号实体
 * 对应数据库表：user_account
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true) // 链式调用（微服务标准）
@TableName("user_account") // MyBatis-Plus 表名映射
@Schema(description = "用户账号实体（登录核心表）")
public class UserAccount {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;

    @Schema(description = "手机号（唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    private String phone;

    @Schema(description = "密码（加密存储）", example = "e10adc3949ba59abbe56e057f20f883e")
    private String password;

    @Schema(description = "状态：1-正常 0-封禁", example = "1")
    private Integer status;

    @Schema(description = "创建时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 00:00:00")
    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    private LocalDateTime updateTime;
}