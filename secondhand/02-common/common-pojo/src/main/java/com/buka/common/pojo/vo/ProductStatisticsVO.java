// ProductStatisticsVO.java
package com.buka.common.pojo.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
@Schema(description = "商品统计VO")
public class ProductStatisticsVO {
    @Schema(description = "总商品数")
    private Long totalProducts;
    @Schema(description = "今日发布商品数")
    private Long todayNewProducts;
    @Schema(description = "待审核商品数")
    private Long pendingAuditProducts;
    @Schema(description = "已上架商品数")
    private Long onSaleProducts;
    @Schema(description = "违规下架商品数")
    private Long violationProducts;
    @Schema(description = "待处理商品举报数")
    private Long pendingProductReports;
}