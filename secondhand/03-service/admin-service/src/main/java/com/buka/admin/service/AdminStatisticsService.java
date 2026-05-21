package com.buka.admin.service;

import com.buka.admin.feign.TradeFeignClient;
import com.buka.common.feign.ProductFeignClient;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.vo.CountTrendVO;
import com.buka.common.pojo.vo.OrderTrendVO;
import com.buka.common.pojo.vo.StatisticsTrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminStatisticsService {

    private final AdminUserService adminUserService;
    private final ProductFeignClient productFeignClient;
    private final TradeFeignClient tradeFeignClient;

    public StatisticsTrendVO getPlatformTrend(int days) {
        if (days < 1) {
            days = 7;
        }
        CountTrendVO users = adminUserService.getNewUserTrend(days);
        CountTrendVO products = unwrap(productFeignClient.getProductTrend(days));
        OrderTrendVO orders = unwrap(tradeFeignClient.getOrderTrend(days));

        StatisticsTrendVO vo = new StatisticsTrendVO();
        vo.setDates(firstNonEmptyDates(users, products, orders));
        vo.setNewUsers(users != null ? users.getCounts() : emptyCounts(days));
        vo.setNewProducts(products != null ? products.getCounts() : emptyCounts(days));
        vo.setNewOrders(orders != null ? orders.getOrderCounts() : emptyCounts(days));
        vo.setTransactionAmounts(
            orders != null ? orders.getTransactionAmounts() : emptyAmounts(days)
        );
        return vo;
    }

    private static List<String> firstNonEmptyDates(CountTrendVO users, CountTrendVO products, OrderTrendVO orders) {
        if (users != null && users.getDates() != null && !users.getDates().isEmpty()) {
            return users.getDates();
        }
        if (products != null && products.getDates() != null && !products.getDates().isEmpty()) {
            return products.getDates();
        }
        if (orders != null && orders.getDates() != null && !orders.getDates().isEmpty()) {
            return orders.getDates();
        }
        return Collections.emptyList();
    }

    private static List<Long> emptyCounts(int days) {
        return Collections.nCopies(Math.max(days, 0), 0L);
    }

    private static List<BigDecimal> emptyAmounts(int days) {
        return Collections.nCopies(Math.max(days, 0), BigDecimal.ZERO);
    }

    private static <T> T unwrap(Result<T> result) {
        if (result == null || result.getData() == null) {
            return null;
        }
        return result.getData();
    }
}
