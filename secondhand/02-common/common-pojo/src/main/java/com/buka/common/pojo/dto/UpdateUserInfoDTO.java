package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "更新用户信息DTO")
public class UpdateUserInfoDTO {
    
    @Schema(description = "用户昵称", example = "二手小管家")
    private String nickname;
    
    @Schema(description = "头像URL", example = "https://xxx.com/avatar.jpg")
    private String avatar;
    
    @Schema(description = "个人简介", example = "热爱二手交易，诚信卖家")
    private String introduction;
}
