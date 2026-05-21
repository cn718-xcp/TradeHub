package com.buka.trade.service;

import java.util.Map;

/**
 * 支付服务接口
 */
public interface PayService {

    /**
     * 生成支付宝支付链接（HTML表单）
     * @param orderNo 订单号
     * @return HTML表单字符串
     */
    String createAlipayPayment(String orderNo);

    /**
     * 处理支付宝异步回调
     * @param params 回调参数
     * @return success 或 fail
     */
    String handleAlipayNotify(Map<String, String> params);
}
