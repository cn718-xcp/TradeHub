package com.buka.common.feign.fallback;

import com.buka.common.feign.client.InteractionFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.ReviewReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class InteractionFeignClientFallback implements FallbackFactory<InteractionFeignClient> {
    @Override
    public InteractionFeignClient create(Throwable cause) {
        log.error("互动服务调用失败: {}", cause.getMessage());
        return new InteractionFeignClient() {
            @Override
            public Result<List<ReviewReport>> getViolationReviewList(Integer pageNum, Integer pageSize) {
                return Result.error("获取违规审核列表失败");
            }

            @Override
            public Result<String> auditReview(ReviewReport auditDTO) {
                return Result.error("审核服务繁忙");
            }
        };
    }
}
