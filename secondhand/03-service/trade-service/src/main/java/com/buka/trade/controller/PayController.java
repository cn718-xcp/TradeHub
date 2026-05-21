package com.buka.trade.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.buka.common.pojo.Result;
import com.buka.trade.service.PayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付控制器
 */
@Tag(name = "支付接口")
@RestController
@RequestMapping("/order/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @Operation(summary = "生成支付宝支付链接")
    @SaCheckLogin
    @PostMapping("/alipay")
    public Result<String> payAlipay(
            @Parameter(description = "订单号", required = true, example = "20240101120000123401")
            @RequestParam String orderNo) {
        // 返回的是一个 HTML 表单字符串，前端可以直接渲染或用 iframe 打开
        String form = payService.createAlipayPayment(orderNo);
        return Result.success(form);
    }

    @Operation(summary = "支付宝异步回调")
    @PostMapping("/alipay/notify")
    public String alipayNotify(HttpServletRequest request) {
        // 将请求参数转为 Map（支付宝是表单提交，不能用 @RequestBody）
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            StringBuilder valueStr = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                if (i == values.length - 1) {
                    valueStr.append(values[i]);
                } else {
                    valueStr.append(values[i]).append(",");
                }
            }
            params.put(name, valueStr.toString());
        }
        
        return payService.handleAlipayNotify(params);
    }
}
