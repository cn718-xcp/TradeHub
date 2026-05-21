package com.buka.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.vo.UserPublicProfileVO;
import com.buka.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户公开资料")
@RestController
@RequestMapping("/user/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final AuthService authService;

    @Operation(summary = "批量获取用户昵称与头像（用于评价、私信等展示）")
    @SaCheckLogin
    @PostMapping("/batch")
    public Result<List<UserPublicProfileVO>> batchProfiles(@RequestBody List<Long> userIds) {
        return Result.success(authService.getPublicProfiles(userIds));
    }
}
