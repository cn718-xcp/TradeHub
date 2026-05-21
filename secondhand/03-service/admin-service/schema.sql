-- 管理员服务数据库表结构
-- 数据库名: secondhand_admin

CREATE DATABASE IF NOT EXISTS `secondhand_admin` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `secondhand_admin`;

-- 管理员账号表
CREATE TABLE IF NOT EXISTS `admin_account` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名（唯一）',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    `role` VARCHAR(20) DEFAULT 'ADMIN' COMMENT '角色：SUPER_ADMIN-超级管理员 ADMIN-普通管理员',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员账号表';

-- 插入默认超级管理员账号（密码：admin123，实际项目中应使用加密后的密码）
INSERT INTO `admin_account` (`username`, `password`, `real_name`, `phone`, `email`, `status`, `role`) VALUES
('admin', 'admin123', '系统管理员', '13800000000', 'admin@secondhand.com', 1, 'SUPER_ADMIN');

-- 管理员操作日志表
CREATE TABLE IF NOT EXISTS `admin_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `admin_id` BIGINT NOT NULL COMMENT '管理员ID',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型：LOGIN-登录 LOGOUT-登出 BAN_USER-封禁用户 UNBAN_USER-解封用户 UPDATE_USER-修改用户信息',
    `operation_desc` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `target_id` BIGINT DEFAULT NULL COMMENT '目标对象ID（如用户ID）',
    `request_params` TEXT COMMENT '请求参数（JSON格式）',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器标识',
    `result` TINYINT DEFAULT 1 COMMENT '操作结果：1-成功 0-失败',
    `error_msg` VARCHAR(1000) DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员操作日志表';
