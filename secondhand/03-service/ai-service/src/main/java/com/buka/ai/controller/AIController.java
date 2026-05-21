package com.buka.ai.controller;

import com.buka.ai.service.AIAuditService;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.ContentGenerateRequest;
import com.buka.common.pojo.dto.ContentGenerateResponse;
import com.buka.common.pojo.dto.PricingSuggestRequest;
import com.buka.common.pojo.dto.PricingSuggestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * AI智能服务控制器
 * 提供定价建议、文案生成等AI能力
 */
@Tag(name = "AI智能服务", description = "提供商品定价建议、文案生成等AI辅助功能")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIAuditService aiAuditService;

    /**
     * AI定价建议接口
     */
    @Operation(
        summary = "AI定价建议", 
        description = "根据商品信息（标题、描述、新旧程度、原价等）智能分析市场行情，给出合理的售价建议"
    )
    @PostMapping("/pricing/suggest")
    public Result<PricingSuggestResponse> suggestPrice(@RequestBody PricingSuggestRequest request) {
        // 参数校验
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return Result.error("商品标题不能为空");
        }
        
        try {
            PricingSuggestResponse response = aiAuditService.suggestPrice(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("定价建议生成失败：" + e.getMessage());
        }
    }

    /**
     * AI商品文案生成接口
     */
    @Operation(
        summary = "AI商品文案生成", 
        description = "根据商品关键信息自动生成吸引人的销售文案，包括优化标题、详细描述和推荐标签"
    )
    @PostMapping("/content/generate")
    public Result<ContentGenerateResponse> generateContent(@RequestBody ContentGenerateRequest request) {
        // 参数校验
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return Result.error("商品标题不能为空");
        }
        if (request.getKeyFeatures() == null || request.getKeyFeatures().trim().isEmpty()) {
            return Result.error("商品关键信息不能为空");
        }
        
        try {
            ContentGenerateResponse response = aiAuditService.generateContent(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("文案生成失败：" + e.getMessage());
        }
    }
}
