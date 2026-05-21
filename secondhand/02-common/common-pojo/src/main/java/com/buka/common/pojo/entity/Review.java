package com.buka.common.pojo.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "product_review") // MongoDB 集合名
@Schema(description = "商品评价实体（MongoDB）")
public class Review {
    @Id
    @Schema(description = "主键ID（MongoDB String ID）", example = "507f1f77bcf86cd799439011")
    private String id; // MongoDB 的 String ID
    
    @Schema(description = "商品ID", example = "1234567890")
    private Long productId;
    
    @Schema(description = "用户ID", example = "1001")
    private Long userId;
    
    @Schema(description = "订单ID（关联订单，证明购买过）", example = "100")
    private Long orderId; // 关联订单，证明你买过
    
    @Schema(description = "商品质量评分（1-5星）", example = "5")
    private Integer productScore;   // 商品质量
    
    @Schema(description = "卖家服务评分（1-5星）", example = "5")
    private Integer serviceScore;   // 卖家服务
    
    @Schema(description = "物流速度评分（1-5星）", example = "5")
    private Integer logisticsScore; // 物流速度
    
    @Schema(description = "评价内容", example = "商品很好，卖家服务态度不错")
    private String content;         // 文字内容
    
    @Schema(description = "评价图片URL列表")
    private List<String> images;    // 图片URL列表
    
    @Schema(description = "父级ID（追评/回复的父ID，主评为null）", example = "507f1f77bcf86cd799439011")
    private String parentId;         // 追评/回复的父ID (如果是主评则为 null 或 "0")
    
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}