package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "AI商品文案生成请求DTO")
public class ContentGenerateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "iPhone 13 Pro")
    private String title;

    @Schema(description = "商品分类名称", example = "数码电子/手机")
    private String categoryName;

    @Schema(description = "商品关键信息简述", requiredMode = Schema.RequiredMode.REQUIRED, 
            example = "128G存储，95新，电池健康度90%，配件齐全，无维修史")
    private String keyFeatures;

    @Schema(description = "新旧程度", example = "95新")
    private String condition;

    @Schema(description = "购买时间", example = "2022年3月")
    private String purchaseTime;

    @Schema(description = "使用情况描述", example = "日常使用，保护得很好")
    private String usageDescription;

    @Schema(description = "瑕疵说明（如有）", example = "屏幕有轻微划痕，不影响使用")
    private String defects;

    @Schema(description = "配件清单", example = "原装充电器、数据线、包装盒")
    private String accessories;

    @Schema(description = "转手原因", example = "换新机了")
    private String sellReason;

    @Schema(description = "文案风格：1-简洁专业 2-详细友好 3-活泼吸引", example = "2")
    private Integer style;
}
