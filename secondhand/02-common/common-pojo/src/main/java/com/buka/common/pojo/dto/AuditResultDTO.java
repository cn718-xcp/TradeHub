package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "审核结果DTO")
public class AuditResultDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "商品ID", example = "1234567890")
    private Long productId;
    
    @Schema(description = "审核状态：0-待审核 1-通过 2-驳回", example = "1")
    private Integer status;
    
    @Schema(description = "驳回原因", example = "图片不清晰")
    private String rejectReason;
}