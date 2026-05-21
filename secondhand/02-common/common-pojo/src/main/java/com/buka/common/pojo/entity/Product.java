package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("p_product")
@Schema(description = "商品实体")
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "商品ID", example = "1234567890")
    private Long id;
    
    @Schema(description = "卖家ID", example = "1001")
    private Long sellerId;
    
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;
    
    @Schema(description = "商品标题", example = "二手iPhone 13 Pro")
    private String title;
    
    @Schema(description = "商品描述", example = "95新，无划痕")
    private String description;
    
    @Schema(description = "售价", example = "5999.00")
    private BigDecimal price;
    
    @Schema(description = "原价", example = "7999.00")
    private BigDecimal originalPrice;
    
    @Schema(description = "库存数量", example = "1")
    private Integer stock;
    
    @Schema(description = "封面图片URL", example = "https://xxx.com/cover.jpg")
    private String coverImage;
    
    @Schema(description = "商品状态：0-待审核 1-已上架 2-已下架", example = "1")
    private Integer status;
    
    @Schema(description = "审核状态：0-待AI审核 2-待人工复核 3-通过 4-拒绝", example = "3")
    private Integer auditStatus;
    
    @Schema(description = "驳回原因", example = "图片不清晰")
    private String rejectReason;
    
    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;
    
    @Schema(description = "所在地区", example = "北京市朝阳区")
    private String location;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
    
    @TableLogic
    @Schema(description = "逻辑删除: 0-未删除 1-已删除", example = "0")
    private Integer deleted;
}