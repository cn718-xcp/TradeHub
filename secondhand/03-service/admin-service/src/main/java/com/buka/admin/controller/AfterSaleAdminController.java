package com.buka.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.buka.admin.feign.TradeFeignClient;
import com.buka.common.pojo.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buka.common.pojo.dto.AdminArbitrateAfterSaleDTO;
import com.buka.common.pojo.entity.AfterSale;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员售后仲裁接口
 */
@Tag(name = "管理员-售后仲裁接口")
@RestController
@RequestMapping("/admin/aftersale")
@RequiredArgsConstructor
public class AfterSaleAdminController {

    private final TradeFeignClient tradeFeignClient;

    @Operation(summary = "待仲裁售后列表")
    @SaCheckLogin
    @GetMapping("/pending-list")
    public Result<Page<AfterSale>> getPendingArbitrationList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        return tradeFeignClient.getPendingArbitrationAfterSales(pageNum, pageSize);
    }

    @Operation(summary = "售后详情")
    @SaCheckLogin
    @GetMapping("/{id}")
    public Result<AfterSale> getAfterSaleDetail(
            @Parameter(description = "售后ID", required = true) @PathVariable Long id) {
        return tradeFeignClient.getAdminAfterSaleDetail(id);
    }

    @Operation(summary = "管理员仲裁售后纠纷")
    @SaCheckLogin
    @PostMapping("/arbitrate")
    public Result<Void> arbitrateAfterSale(@Valid @RequestBody AdminArbitrateAfterSaleDTO dto) {
        // 从 Sa-Token 获取当前登录管理员ID
        Long adminId = StpUtil.getLoginIdAsLong();
        
        // 通过Feign调用trade-service的仲裁接口
        return tradeFeignClient.arbitrateAfterSale(dto.getAfterSaleId(), 
                dto.getArbitrateResult(), dto.getArbitrateReason(), adminId);
    }
}
