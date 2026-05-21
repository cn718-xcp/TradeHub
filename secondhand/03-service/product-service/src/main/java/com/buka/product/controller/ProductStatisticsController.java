// ProductStatisticsController.java
package com.buka.product.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.Product;
import com.buka.common.pojo.entity.ProductReport;
import com.buka.common.pojo.vo.CountTrendVO;
import com.buka.common.pojo.vo.ProductStatisticsVO;
import com.buka.common.util.TrendDateHelper;
import com.buka.product.mapper.ProductMapper;
import com.buka.product.mapper.ProductReportMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "商品统计接口")
@RestController
@RequestMapping("/product/statistics")
@RequiredArgsConstructor
public class ProductStatisticsController {
    private final ProductMapper productMapper;
    private final ProductReportMapper productReportMapper;

    @Operation(summary = "商品统计数据")
    @GetMapping
    public Result<ProductStatisticsVO> getProductStatistics() {
        ProductStatisticsVO vo = new ProductStatisticsVO();
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

        // 总商品数
        vo.setTotalProducts(productMapper.selectCount(null));
        // 今日发布商品数
        vo.setTodayNewProducts(productMapper.selectCount(
            new LambdaQueryWrapper<Product>().between(Product::getCreateTime, todayStart, todayEnd)
        ));
        // 待人工复核商品数
        vo.setPendingAuditProducts(productMapper.selectCount(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getAuditStatus, 2)
                .eq(Product::getStatus, 0)
        ));
        // 待处理商品举报（status=0）
        vo.setPendingProductReports(productReportMapper.selectCount(
            new LambdaQueryWrapper<ProductReport>().eq(ProductReport::getStatus, 0)
        ));
        // 已上架商品数（status=1）
        vo.setOnSaleProducts(productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)
        ));
        // 违规下架商品数（status=2）
        vo.setViolationProducts(productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getStatus, 2)
        ));
        return Result.success(vo);
    }

    @Operation(summary = "商品新增趋势（近 N 日）")
    @GetMapping("/trend")
    public Result<CountTrendVO> getProductTrend(@RequestParam(defaultValue = "7") int days) {
        CountTrendVO vo = new CountTrendVO();
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        TrendDateHelper.forEachDay(days, (day, label) -> {
            dates.add(label);
            counts.add(productMapper.selectCount(
                new LambdaQueryWrapper<Product>().between(
                    Product::getCreateTime,
                    TrendDateHelper.dayStart(day),
                    TrendDateHelper.dayEnd(day)
                )
            ));
        });
        vo.setDates(dates);
        vo.setCounts(counts);
        return Result.success(vo);
    }
}