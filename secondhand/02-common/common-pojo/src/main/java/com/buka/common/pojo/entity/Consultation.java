package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("i_consultation")
@Schema(description = "售前咨询实体")
public class Consultation {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID", example = "1")
    private Long id;
    
    @Schema(description = "商品ID", example = "1234567890")
    private Long productId;
    
    @Schema(description = "提问用户ID", example = "1001")
    private Long userId;
    
    @Schema(description = "目标用户ID（卖家）", example = "1002")
    private Long targetUserId;
    
    @Schema(description = "咨询内容", example = "这个商品还有货吗？")
    private String content;
    
    @Schema(description = "父级ID（用于回复）", example = "0")
    private Long parentId;
    
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}