package com.buka.ai.controller;

import com.buka.ai.service.AIAuditService;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ProductAuditDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "AI审核测试接口")
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final AIAuditService aiAuditService;

    @Operation(summary = "手动触发审核测试")
    @PostMapping("/audit")
    public Result<String> testAudit(@RequestBody ProductAuditDTO dto) {
        aiAuditService.auditProduct(dto);
        return Result.success("已提交审核，请查看日志");
    }
}