package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "注册请求DTO")
public class RegisterDTO {
    @Schema(description = "手机号", example = "13800138000")
    private String phone;
    
    @Schema(description = "验证码", example = "123456")
    private String code;
    
    @Schema(description = "密码", example = "e10adc3949ba59abbe56e057f20f883e")
    private String password;
    
    @Schema(description = "昵称", example = "二手小管家")
    private String nickname;
}