// ReviewReport.java
package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("i_review_report")
@Schema(description = "评价举报实体")
public class ReviewReport implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "举报ID", example = "1")
    private Long id;

    @Schema(description = "被举报评价ID（MongoDB的ID）", example = "507f1f77bcf86cd799439011")
    private String reviewId;

    @Schema(description = "举报人ID", example = "1001")
    private Long reporterId;

    @Schema(description = "举报类型：1-低俗色情 2-人身攻击 3-虚假信息 4-其他", example = "1")
    private Integer reportType;

    @Schema(description = "举报原因", example = "评价包含人身攻击内容")
    private String reason;

    @Schema(description = "凭证图片URL，多个用逗号分隔", example = "https://xxx.com/img1.jpg,https://xxx.com/img2.jpg")
    private String images;

    @Schema(description = "处理状态：0-待处理 1-处理中 2-已处理 3-已忽略", example = "0")
    private Integer status;

    @Schema(description = "处理结果说明", example = "经查证属实，已删除评价")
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
}