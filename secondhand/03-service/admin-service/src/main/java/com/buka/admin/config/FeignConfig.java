package com.buka.admin.config;

import cn.dev33.satoken.stp.StpUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 配置类 - 自动传递 Sa-Token
 */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 获取当前登录用户的 token
                String token = StpUtil.getTokenValue();
                if (token != null && !token.isEmpty()) {
                    // 将 token 添加到 Feign 请求头中
                    template.header("Authorization", "Bearer " + token);
                }
            }
        };
    }
}
