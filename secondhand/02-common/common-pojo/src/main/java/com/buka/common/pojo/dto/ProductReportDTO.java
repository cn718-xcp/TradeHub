package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "商品举报请求DTO")
public class ProductReportDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "被举报商品ID", required = true, example = "1234567890")
    private Long productId;
    
    @NotNull(message = "举报类型不能为空")
    @Schema(description = "举报类型: 1-虚假信息 2-违禁品 3-价格异常 4-侵权 5-其他", required = true, example = "1")
    private Integer reportType;
    
    @NotBlank(message = "举报原因不能为空")
    @Schema(description = "举报原因描述", required = true, example = "商品描述与实际不符，存在虚假宣传")
    private String reason;
    
    @Schema(description = "举报凭证图片URL，多个用逗号分隔", example = "https://xxx.com/img1.jpg,https://xxx.com/img2.jpg")
    private String images;
}
