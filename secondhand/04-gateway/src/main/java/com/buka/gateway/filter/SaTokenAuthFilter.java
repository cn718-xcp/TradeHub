package com.buka.gateway.filter;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Sa-Token 网关鉴权过滤器
 */
@Slf4j
@Component
public class SaTokenAuthFilter implements GlobalFilter, Ordered {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        
        // 白名单路径，不需要鉴权
        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        try {
            // 检查是否登录
            StpUtil.checkLogin();
            
            // 将用户ID放入请求头，供下游服务使用
            Object loginId = StpUtil.getLoginId();
            exchange.getRequest().mutate()
                    .header("X-User-Id", String.valueOf(loginId))
                    .build();
                    
        } catch (NotLoginException e) {
            log.warn("网关鉴权失败: {}", e.getMessage());
            return writeErrorResponse(exchange, HttpStatus.UNAUTHORIZED, 
                    resolveNotLoginMessage(e));
        } catch (Exception e) {
            log.error("网关鉴权异常", e);
            return writeErrorResponse(exchange, HttpStatus.UNAUTHORIZED, 
                    "登录状态无效，请重新登录");
        }

        return chain.filter(exchange);
    }

    /**
     * 判断是否为白名单路径
     */
    private boolean isWhiteList(String path) {
        return path.startsWith("/api/user/auth/") || 
               path.startsWith("/api/admin/auth/") ||
               path.startsWith("/doc.html") ||
               path.startsWith("/swagger-resources") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/webjars");
    }

    /**
     * 写入错误响应
     */
    private Mono<Void> writeErrorResponse(ServerWebExchange exchange, 
                                          HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> response = new HashMap<>();
        response.put("code", status.value());
        response.put("msg", message);
        response.put("data", null);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(response);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("写入错误响应失败", e);
            return exchange.getResponse().setComplete();
        }
    }

    /**
     * 解析未登录异常消息
     */
    private String resolveNotLoginMessage(NotLoginException e) {
        return switch (e.getType()) {
            case NotLoginException.TOKEN_TIMEOUT -> "登录已过期，请重新登录";
            case NotLoginException.BE_REPLACED -> "您的账号已在其他设备登录";
            case NotLoginException.KICK_OUT -> "您已被强制下线，请重新登录";
            case NotLoginException.NOT_TOKEN -> "请先登录";
            case NotLoginException.INVALID_TOKEN -> "登录凭证无效，请重新登录";
            default -> "登录已失效，请重新登录";
        };
    }

    @Override
    public int getOrder() {
        return -100; // 优先级较高
    }
}
