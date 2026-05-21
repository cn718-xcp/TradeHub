package com.buka.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ChangePasswordDTO;
import com.buka.common.pojo.dto.LoginDTO;
import com.buka.common.pojo.dto.RegisterDTO;
import com.buka.common.pojo.dto.ResetPasswordDTO;
import com.buka.common.pojo.dto.UpdateUserInfoDTO;
import com.buka.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户认证接口")
@RestController
@RequestMapping("/user/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "发送验证码")
    @PostMapping("/sendCode")
    public Result<Void> sendCode(
            @Parameter(description = "手机号", required = true, example = "13800138000")
            @RequestParam("phone") String phone) {
        authService.sendCode(phone);
        return Result.success();
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    @Operation(summary = "用户登录（返回Token）")
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginDTO dto) {
        String token = authService.login(dto);
        return Result.success(token);
    }

    @Operation(summary = "获取当前用户信息（兼容旧前端，建议使用 /detail）")
    @SaCheckLogin
    @GetMapping("/userInfo")
    public Result<com.buka.common.pojo.entity.UserInfo> getUserInfo() {
        Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return Result.success(authService.getUserDetail(userId));
    }

    @Operation(summary = "获取用户详细信息")
    @SaCheckLogin
    @GetMapping("/detail")
    public Result<com.buka.common.pojo.entity.UserInfo> getUserDetail() {
        Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        com.buka.common.pojo.entity.UserInfo userInfo = authService.getUserDetail(userId);
        return Result.success(userInfo);
    }

    @Operation(summary = "用户登出")
    @SaCheckLogin
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @Operation(summary = "编辑个人信息")
    @SaCheckLogin
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@Valid @RequestBody UpdateUserInfoDTO dto) {
        authService.updateUserInfo(dto);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @SaCheckLogin
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto);
        return Result.success();
    }

    @Operation(summary = "发送重置密码验证码")
    @PostMapping("/sendResetCode")
    public Result<Void> sendResetCode(
            @Parameter(description = "手机号", required = true, example = "13800138000")
            @RequestParam("phone") String phone) {
        authService.sendResetPasswordCode(phone);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(dto);
        return Result.success();
    }
}