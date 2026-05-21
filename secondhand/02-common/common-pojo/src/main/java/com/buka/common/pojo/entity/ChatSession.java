// ChatSession.java
package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("i_chat_session")
@Schema(description = "聊天会话实体")
public class ChatSession implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "会话ID", example = "1")
    private Long id;

    @Schema(description = "用户1ID（较小的ID）", example = "1001")
    private Long user1Id;

    @Schema(description = "用户2ID（较大的ID）", example = "1002")
    private Long user2Id;

    @Schema(description = "最后一条消息内容", example = "好的，明天发货")
    private String lastMessage;

    @Schema(description = "最后消息时间", example = "2024-01-01 12:00:00")
    private LocalDateTime lastMessageTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}