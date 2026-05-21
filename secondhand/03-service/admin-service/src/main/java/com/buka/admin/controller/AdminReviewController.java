// AdminReviewController.java（admin-service模块）
package com.buka.admin.controller;

import com.buka.common.feign.client.InteractionFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.ReviewReport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理员评价审核")
@RestController
@RequestMapping("/admin/review")
public class AdminReviewController {

    @Autowired
    private InteractionFeignClient interactionFeignClient;

    @Operation(summary = "管理员查询所有违规评价")
    @GetMapping("/violation-list")
    public Result<List<ReviewReport>> getViolationList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return interactionFeignClient.getViolationReviewList(pageNum, pageSize);
    }

    @Operation(summary = "管理员审核违规评价")
    @PostMapping("/audit")
    public Result<String> auditReview(@RequestBody ReviewReport auditDTO) {
        return interactionFeignClient.auditReview(auditDTO);
    }
}