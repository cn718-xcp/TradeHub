package com.buka.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.buka.common.pojo.dto.LogisticsInputDTO;
import com.buka.common.pojo.entity.LogisticsTrack;
import com.buka.common.pojo.entity.Order;
import com.buka.trade.mapper.LogisticsTrackMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 物流服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsService extends ServiceImpl<LogisticsTrackMapper, LogisticsTrack> {

    private final OrderService orderService;

    /**
     * 录入物流信息（卖家发货时调用）
     * @param orderNo 订单号
     * @param logisticsDTO 物流信息DTO
     * @param sellerId 卖家ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void inputLogistics(String orderNo, LogisticsInputDTO logisticsDTO, Long sellerId) {
        // 1. 查询订单信息
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 权限校验：只能由卖家录入物流信息
        if (!order.getSellerId().equals(sellerId)) {
            throw new RuntimeException("无权操作此订单的物流信息");
        }
        
        // 3. 状态校验：只有已支付待发货的订单可以录入物流
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不允许录入物流信息，当前状态: " + order.getStatus());
        }
        
        // 4. 更新订单物流信息和状态
        order.setLogisticsNo(logisticsDTO.getLogisticsNo());
        order.setLogisticsCompany(logisticsDTO.getLogisticsCompany());
        order.setStatus(2); // 已发货
        order.setDeliveryTime(LocalDateTime.now());
        orderService.updateById(order);
        
        // 5. 创建物流轨迹记录
        LogisticsTrack track = new LogisticsTrack();
        track.setOrderNo(orderNo);
        track.setLogisticsNo(logisticsDTO.getLogisticsNo());
        track.setLogisticsCompany(logisticsDTO.getLogisticsCompany());
        
        // 初始化物流轨迹JSON（模拟第一条轨迹）
        Map<String, Object> initialTrack = new HashMap<>();
        initialTrack.put("time", LocalDateTime.now().toString());
        initialTrack.put("status", "已发货");
        initialTrack.put("location", "商家仓库");
        initialTrack.put("description", "包裹已从商家仓库发出");
        
        track.setTrackInfo("{\"tracks\":[" + mapToJson(initialTrack) + "]}");
        track.setLatestStatus("已发货");
        track.setLatestLocation("商家仓库");
        track.setLatestTime(LocalDateTime.now());
        
        this.save(track);
        
        log.info("物流信息录入成功，订单号: {}, 物流单号: {}, 物流公司: {}", 
                orderNo, logisticsDTO.getLogisticsNo(), logisticsDTO.getLogisticsCompany());
    }

    /**
     * 查询物流轨迹
     * @param orderNo 订单号
     * @param userId 用户ID（买家或卖家）
     * @return 物流轨迹信息
     */
    public LogisticsTrack getLogisticsTrack(String orderNo, Long userId) {
        // 1. 查询订单信息（权限校验）
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 权限校验：只能查看自己相关的订单物流
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new RuntimeException("无权查看此订单的物流信息");
        }
        
        // 3. 查询物流轨迹
        LogisticsTrack track = this.getOne(
            new LambdaQueryWrapper<LogisticsTrack>().eq(LogisticsTrack::getOrderNo, orderNo)
        );
        
        if (track == null) {
            // 如果订单上有物流单号和公司，但还没有轨迹记录，返回一个基于订单信息的默认轨迹对象
            if (order.getLogisticsNo() != null && !order.getLogisticsNo().isEmpty() &&
                order.getLogisticsCompany() != null && !order.getLogisticsCompany().isEmpty()) {
                
                LogisticsTrack defaultTrack = new LogisticsTrack();
                defaultTrack.setOrderNo(orderNo);
                defaultTrack.setLogisticsNo(order.getLogisticsNo());
                defaultTrack.setLogisticsCompany(order.getLogisticsCompany());
                defaultTrack.setLatestStatus("已发货");
                defaultTrack.setLatestLocation("商家仓库");
                defaultTrack.setLatestTime(order.getDeliveryTime() != null ? order.getDeliveryTime() : LocalDateTime.now());
                
                // 初始化简单的轨迹信息
                Map<String, Object> initialTrack = new HashMap<>();
                initialTrack.put("time", defaultTrack.getLatestTime().toString());
                initialTrack.put("status", "已发货");
                initialTrack.put("location", "商家仓库");
                initialTrack.put("description", "包裹已从商家仓库发出");
                
                defaultTrack.setTrackInfo("{\"tracks\":[" + mapToJson(initialTrack) + "]}");
                
                return defaultTrack;
            } else {
                // 如果连物流单号都没有，才抛出异常或返回null（这里选择返回null，让前端处理）
                return null;
            }
        }
        
        return track;
    }

    /**
     * 简单的Map转JSON字符串（实际项目中应使用Jackson或Gson）
     */
    private String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
            first = false;
        }
        json.append("}");
        return json.toString();
    }
}
