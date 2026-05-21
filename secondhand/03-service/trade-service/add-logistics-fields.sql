-- 物流相关数据库表结构补充
-- 用于添加订单物流信息和物流轨迹记录

USE `secondhand_trade`;

-- 1. 为订单表添加物流信息字段
ALTER TABLE `t_order` 
ADD COLUMN `logistics_no` VARCHAR(100) DEFAULT NULL COMMENT '物流单号' AFTER `delivery_time`,
ADD COLUMN `logistics_company` VARCHAR(100) DEFAULT NULL COMMENT '物流公司名称' AFTER `logistics_no`;

-- 2. 创建物流轨迹记录表
CREATE TABLE IF NOT EXISTS `t_logistics_track` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `logistics_no` VARCHAR(100) NOT NULL COMMENT '物流单号',
    `logistics_company` VARCHAR(100) NOT NULL COMMENT '物流公司名称',
    `track_info` TEXT NOT NULL COMMENT '物流轨迹信息JSON格式',
    `latest_status` VARCHAR(100) DEFAULT NULL COMMENT '最新物流状态描述',
    `latest_location` VARCHAR(200) DEFAULT NULL COMMENT '最新物流位置',
    `latest_time` DATETIME DEFAULT NULL COMMENT '最新物流时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_logistics_no` (`logistics_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流轨迹记录表';

-- 3. 为售后申请表添加管理员仲裁相关字段
ALTER TABLE `t_aftersale` 
ADD COLUMN `arbitrate_status` TINYINT DEFAULT 0 COMMENT '仲裁状态: 0-无需仲裁 1-申请仲裁 2-仲裁中 3-仲裁完成' AFTER `reject_reason`,
ADD COLUMN `arbitrate_result` TINYINT DEFAULT NULL COMMENT '仲裁结果: 1-支持买家 2-支持卖家' AFTER `arbitrate_status`,
ADD COLUMN `arbitrate_reason` VARCHAR(1000) DEFAULT NULL COMMENT '仲裁原因说明' AFTER `arbitrate_result`,
ADD COLUMN `arbitrator_id` BIGINT DEFAULT NULL COMMENT '仲裁人ID（管理员）' AFTER `arbitrate_reason`,
ADD COLUMN `arbitrate_time` DATETIME DEFAULT NULL COMMENT '仲裁时间' AFTER `arbitrator_id`;

-- 验证字段是否添加成功
DESC `t_order`;
DESC `t_logistics_track`;
DESC `t_aftersale`;
