// InteractionFeignClient.java（common-feign模块）
package com.buka.common.feign.client;

import com.buka.common.feign.fallback.InteractionFeignClientFallback;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.ReviewReport;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "sh-interaction", fallbackFactory = InteractionFeignClientFallback.class)
public interface InteractionFeignClient {
    @GetMapping("/interaction/admin/review/violation-list")
    Result<List<ReviewReport>> getViolationReviewList(@RequestParam("pageNum") Integer pageNum,
                                                        @RequestParam("pageSize") Integer pageSize);

    @PostMapping("/interaction/admin/review/audit")
    Result<String> auditReview(@RequestBody ReviewReport auditDTO);
}