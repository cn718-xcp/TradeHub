package com.buka.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.buka.admin.service.AdminAuthService;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.AdminLoginDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员认证接口
 */
@Tag(name = "管理员-认证接口")
@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @Operation(summary = "管理员登录", description = "使用用户名和密码登录管理员后台")
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody AdminLoginDTO dto) {
        String token = adminAuthService.login(dto);
        return Result.success(token);
    }

    @Operation(summary = "管理员登出", description = "清除管理员登录状态")
    @SaCheckLogin
    @PostMapping("/logout")
    public Result<Void> logout() {
        adminAuthService.logout();
        return Result.success();
    }
}
