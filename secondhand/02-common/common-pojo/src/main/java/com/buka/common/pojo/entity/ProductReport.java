package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("p_product_report")
@Schema(description = "商品举报实体")
public class ProductReport implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "举报ID", example = "1")
    private Long id;
    
    @Schema(description = "被举报商品ID", example = "1234567890")
    private Long productId;
    
    @Schema(description = "举报人ID", example = "1001")
    private Long reporterId;
    
    @Schema(description = "举报类型: 1-虚假信息 2-违禁品 3-价格异常 4-侵权 5-其他", example = "1")
    private Integer reportType;
    
    @Schema(description = "举报原因描述", example = "商品描述与实际不符")
    private String reason;
    
    @Schema(description = "举报凭证图片URL，多个用逗号分隔", example = "https://xxx.com/img1.jpg,https://xxx.com/img2.jpg")
    private String images;
    
    @Schema(description = "处理状态: 0-待处理 1-处理中 2-已处理 3-已忽略", example = "0")
    private Integer status;
    
    @Schema(description = "处理结果说明", example = "经查证属实，已下架商品")
    private String handleResult;
    
    @Schema(description = "处理人ID（管理员）", example = "9999")
    private Long handlerId;
    
    @Schema(description = "处理时间", example = "2024-01-02 10:00:00")
    private LocalDateTime handleTime;
    
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "举报时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    @Schema(description = "被举报商品标题（列表展示用）")
    private String productTitle;
}
