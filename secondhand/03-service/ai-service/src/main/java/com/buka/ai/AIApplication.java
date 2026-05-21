package com.buka.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * AI服务启动类
 * 注意：AI服务不需要数据库，已排除DataSource自动配置
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class AIApplication {
    public static void main(String[] args) {
        SpringApplication.run(AIApplication.class, args);
    }
}
