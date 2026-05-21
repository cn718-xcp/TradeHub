package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("p_category")
@Schema(description = "商品分类实体")
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "分类ID", example = "1")
    private Long id;
    
    @Schema(description = "分类名称", example = "数码电子")
    private String name;
    
    @Schema(description = "父分类ID，0表示一级分类", example = "0")
    private Long parentId;
    
    @Schema(description = "分类层级: 1-一级分类 2-二级分类", example = "1")
    private Integer level;
    
    @Schema(description = "排序值，数值越小越靠前", example = "1")
    private Integer sortOrder;
    
    @Schema(description = "分类图标URL", example = "https://xxx.com/icon.png")
    private String icon;
    
    @Schema(description = "状态: 0-禁用 1-启用", example = "1")
    private Integer status;
    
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

