// StatisticsController.java
package com.buka.admin.controller;
import cn.dev33.satoken.annotation.SaCheckLogin;
import com.buka.admin.feign.TradeFeignClient;
import com.buka.admin.service.AdminStatisticsService;
import com.buka.admin.service.AdminUserService;
import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.vo.OrderStatisticsVO;
import com.buka.common.pojo.vo.ProductStatisticsVO;
import com.buka.common.pojo.vo.StatisticsTrendVO;
import com.buka.common.pojo.vo.UserStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理员-统计接口")
@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final AdminUserService adminUserService;
    private final AdminStatisticsService adminStatisticsService;
    private final ProductFeignClient productFeignClient;
    private final TradeFeignClient tradeFeignClient;

    @Operation(summary = "用户统计数据")
    @SaCheckLogin
    @GetMapping("/user")
    public Result<UserStatisticsVO> getUserStatistics() {
        return Result.success(adminUserService.getUserStatistics());
    }

    @Operation(summary = "商品统计数据")
    @SaCheckLogin
    @GetMapping("/product")
    public Result<ProductStatisticsVO> getProductStatistics() {
        return productFeignClient.getProductStatistics();
    }

    @Operation(summary = "订单统计数据")
    @SaCheckLogin
    @GetMapping("/order")
    public Result<OrderStatisticsVO> getOrderStatistics() {
        return tradeFeignClient.getOrderStatistics();
    }

    @Operation(summary = "平台趋势（近 N 日）")
    @SaCheckLogin
    @GetMapping("/trend")
    public Result<StatisticsTrendVO> getPlatformTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatisticsService.getPlatformTrend(days));
    }
}