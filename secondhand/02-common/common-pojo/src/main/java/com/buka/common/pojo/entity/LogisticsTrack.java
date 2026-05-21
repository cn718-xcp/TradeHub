package com.buka.common.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物流轨迹记录实体
 */
@Data
@TableName("t_logistics_track")
@Schema(description = "物流轨迹记录实体")
public class LogisticsTrack implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "物流公司名称")
    private String logisticsCompany;

    @Schema(description = "物流轨迹信息JSON格式")
    private String trackInfo;

    @Schema(description = "最新物流状态描述")
    private String latestStatus;

    @Schema(description = "最新物流位置")
    private String latestLocation;

    @Schema(description = "最新物流时间")
    private LocalDateTime latestTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
