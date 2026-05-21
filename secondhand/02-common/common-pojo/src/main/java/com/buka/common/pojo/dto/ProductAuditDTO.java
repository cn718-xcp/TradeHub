package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "商品审核DTO")
public class ProductAuditDTO {
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "商品ID", example = "1234567890")
    private Long productId;
    
    @Schema(description = "商品标题", example = "二手iPhone 13 Pro")
    private String title;
    
    @Schema(description = "商品描述", example = "95新，无划痕")
    private String description;
    
    @Schema(description = "图片URL列表")
    private List<String> imageUrls; // 图片URL（文本审核先只传文本，图片审核需额外调用视觉模型）
    
    @Schema(description = "审核状态：1-通过 2-驳回", example = "1")
    private Integer auditStatus;
    
    @Schema(description = "驳回原因", example = "图片不清晰")
    private String rejectReason;
}