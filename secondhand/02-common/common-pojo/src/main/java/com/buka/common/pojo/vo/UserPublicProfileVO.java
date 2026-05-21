package com.buka.common.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户公开资料（昵称、头像）")
public class UserPublicProfileVO {

    @Schema(description = "用户账号 ID")
    private Long userId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像 URL")
    private String avatar;
}
