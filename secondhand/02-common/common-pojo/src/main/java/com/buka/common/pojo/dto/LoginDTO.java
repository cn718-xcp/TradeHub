package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录请求DTO")
public class LoginDTO {
    @Schema(description = "手机号", example = "13800138000")
    private String phone;
    
    @Schema(description = "验证码", example = "123456")
    private String code; // 验证码
    
    @Schema(description = "密码（可选）", example = "e10adc3949ba59abbe56e057f20f883e")
    private String password; // 密码 (可选)
    
    @Schema(description = "登录类型：1-验证码登录 2-密码登录", example = "1")
    private Integer loginType; // 1:验证码登录 2:密码登录
}