// ChatMessage.java（MongoDB）
package com.buka.common.pojo.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "chat_message")
@Schema(description = "聊天消息实体（MongoDB）")
public class ChatMessage {
    @Id
    @Schema(description = "主键ID（MongoDB String ID）", example = "507f1f77bcf86cd799439011")
    private String id;

    @Schema(description = "会话ID", example = "1")
    private Long sessionId;

    @Schema(description = "发送者ID", example = "1001")
    private Long senderId;

    @Schema(description = "接收者ID", example = "1002")
    private Long receiverId;

    @Schema(description = "消息内容", example = "你好，这个商品还在吗？")
    private String content;

    @Schema(description = "消息类型：TEXT-文本 IMAGE-图片", example = "TEXT")
    private String type;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}