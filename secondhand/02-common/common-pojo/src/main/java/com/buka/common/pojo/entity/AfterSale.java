package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 售后申请实体
 */
@Data
@TableName("t_aftersale")
@Schema(description = "售后申请实体")
public class AfterSale implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "售后ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "买家ID")
    private Long buyerId;

    @Schema(description = "卖家ID")
    private Long sellerId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称快照")
    private String productName;

    @Schema(description = "商品图片快照")
    private String productImage;

    @Schema(description = "订单金额")
    private BigDecimal orderPrice;

    @Schema(description = "申请退款金额")
    private BigDecimal refundAmount;

    /**
     * 售后类型: 1-仅退款 2-退货退款
     */
    @Schema(description = "售后类型: 1-仅退款 2-退货退款")
    private Integer type;

    @Schema(description = "申请原因")
    private String reason;

    @Schema(description = "问题详细描述")
    private String description;

    @Schema(description = "凭证图片URL，多个用逗号分隔")
    private String evidenceImages;

    /**
     * 售后状态: 
     * 0-待处理 
     * 1-商家同意 
     * 2-商家拒绝 
     * 3-买家已退货 
     * 4-退款成功 
     * 5-退款失败 
     * 6-已取消
     */
    @Schema(description = "售后状态: 0-待处理 1-商家同意 2-商家拒绝 3-买家已退货 4-退款成功 5-退款失败 6-已取消")
    private Integer status;

    @Schema(description = "商家拒绝原因")
    private String rejectReason;

    /**
     * 仲裁状态: 
     * 0-无需仲裁 
     * 1-申请仲裁 
     * 2-仲裁中 
     * 3-仲裁完成
     */
    @Schema(description = "仲裁状态: 0-无需仲裁 1-申请仲裁 2-仲裁中 3-仲裁完成")
    private Integer arbitrateStatus;

    /**
     * 仲裁结果: 1-支持买家 2-支持卖家
     */
    @Schema(description = "仲裁结果: 1-支持买家 2-支持卖家")
    private Integer arbitrateResult;

    @Schema(description = "仲裁原因说明")
    private String arbitrateReason;

    @Schema(description = "仲裁人ID（管理员）")
    private Long arbitratorId;

    @Schema(description = "仲裁时间")
    private LocalDateTime arbitrateTime;

    @Schema(description = "退货物流单号")
    private String returnLogisticsNo;

    @Schema(description = "退货物流公司")
    private String returnLogisticsCompany;

    @Schema(description = "商家处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "退款完成时间")
    private LocalDateTime refundTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "申请时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
