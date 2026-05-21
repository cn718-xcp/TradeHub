package com.buka.common.security.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 自动注册 common-security 下的配置与全局异常处理（各微服务引入 common-security 即可生效）。
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.buka.common.security")
public class SecurityAutoConfiguration {
}
