// Notification.java
package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("i_notification")
@Schema(description = "消息通知实体")
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "通知ID", example = "1")
    private Long id;

    @Schema(description = "接收用户ID", example = "1001")
    private Long userId;

    @Schema(description = "通知类型：REVIEW-评价 FAVORITE-收藏 CONSULT-咨询 ORDER-订单", example = "FAVORITE")
    private String type;

    @Schema(description = "关联ID（如商品ID、订单ID）", example = "1234567890")
    private Long relatedId;

    @Schema(description = "通知内容", example = "用户1002收藏了你的商品")
    private String content;

    @Schema(description = "是否已读：0-未读 1-已读", example = "0")
    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}