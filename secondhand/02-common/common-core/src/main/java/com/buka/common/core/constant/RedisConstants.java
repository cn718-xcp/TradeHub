package com.buka.common.core.constant;

public interface RedisConstants {
    String LOGIN_CODE_KEY = "login:code:";
    Long LOGIN_CODE_TTL = 5L; // 5分钟过期
    
    String RESET_PASSWORD_CODE_KEY = "reset:password:code:";
    Long RESET_PASSWORD_CODE_TTL = 5L; // 5分钟过期
}