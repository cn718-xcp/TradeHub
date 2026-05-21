package com.buka.admin.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.dto.AdminLoginDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 管理员认证服务
 * 注：管理员信息存储在Redis中，实际项目应使用数据库
 */
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final StringRedisTemplate stringRedisTemplate;
    private final HttpServletRequest request;

    // 默认管理员账号（实际项目应从数据库或配置文件读取）
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123"; // 实际项目应加密
    private static final Long ADMIN_ID = 9999L;

    /**
     * 管理员登录
     */
    public String login(AdminLoginDTO dto) {
        // 1. 校验用户名和密码
        if (!ADMIN_USERNAME.equals(dto.getUsername())) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (!ADMIN_PASSWORD.equals(dto.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 2. 登录成功，生成Token
        StpUtil.login(ADMIN_ID);
        String token = StpUtil.getTokenValue();

        // 3. 记录登录日志到Redis
        String logKey = "admin:login:log:" + ADMIN_ID;
        Map<String, String> logData = new HashMap<>();
        logData.put("loginTime", LocalDateTime.now().toString());
        logData.put("ip", getClientIp());
        stringRedisTemplate.opsForHash().putAll(logKey, logData);
        stringRedisTemplate.expire(logKey, 30, TimeUnit.DAYS);

        return token;
    }

    /**
     * 管理员登出
     */
    public void logout() {
        StpUtil.logout();
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP
        if (StrUtil.isNotBlank(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
