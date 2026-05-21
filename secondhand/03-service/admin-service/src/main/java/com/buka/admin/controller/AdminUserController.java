package com.buka.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.admin.service.AdminUserService;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.AdminUpdateUserDTO;
import com.buka.common.pojo.entity.UserAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员用户管理接口
 */
@Tag(name = "管理员-用户管理接口")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "用户列表（分页+筛选）", description = "查询所有用户，支持按手机号和状态筛选")
    @SaCheckLogin
    @GetMapping("/list")
    public Result<Page<UserAccount>> getUserList(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "手机号（可选）", example = "138")
            @RequestParam(required = false) String phone,
            @Parameter(description = "状态：1-正常 0-封禁（可选）", example = "1")
            @RequestParam(required = false) Integer status) {
        
        Page<UserAccount> page = adminUserService.getUserList(pageNum, pageSize, phone, status);
        return Result.success(page);
    }

    @Operation(summary = "获取用户详细信息", description = "根据用户ID获取用户账号和扩展信息")
    @SaCheckLogin
    @GetMapping("/{id}")
    public Result<AdminUserService.UserDetailVO> getUserDetail(
            @Parameter(description = "用户ID", required = true, example = "1001")
            @PathVariable Long id) {
        
        AdminUserService.UserDetailVO detail = adminUserService.getUserDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "编辑用户信息", description = "管理员修改用户的昵称、头像、简介等信息")
    @SaCheckLogin
    @PutMapping("/{id}")
    public Result<Void> updateUser(
            @Parameter(description = "用户ID", required = true, example = "1001")
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateUserDTO dto) {
        
        adminUserService.updateUser(id, dto);
        return Result.success();
    }

    @Operation(summary = "封禁用户", description = "封禁违规用户账号，禁止登录")
    @SaCheckLogin
    @PostMapping("/ban/{id}")
    public Result<Void> banUser(
            @Parameter(description = "用户ID", required = true, example = "1001")
            @PathVariable Long id) {
        
        adminUserService.banUser(id);
        return Result.success();
    }

    @Operation(summary = "解封用户", description = "解除用户账号封禁，恢复正常状态")
    @SaCheckLogin
    @PostMapping("/unban/{id}")
    public Result<Void> unbanUser(
            @Parameter(description = "用户ID", required = true, example = "1001")
            @PathVariable Long id) {
        
        adminUserService.unbanUser(id);
        return Result.success();
    }
}
