package com.buka.common.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "按日计数趋势")
public class CountTrendVO {
    @Schema(description = "日期标签，如 05-20")
    private List<String> dates;

    @Schema(description = "每日数量")
    private List<Long> counts;
}
