-- 商品服务数据库表结构补充
-- 用于添加缺失的字段和新建举报表

USE `secondhand_product`;

-- 1. 为商品表添加逻辑删除字段
ALTER TABLE `p_product` 
ADD COLUMN `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除' AFTER `update_time`;

-- 2. 创建商品举报表
CREATE TABLE IF NOT EXISTS `p_product_report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `product_id` BIGINT NOT NULL COMMENT '被举报商品ID',
    `reporter_id` BIGINT NOT NULL COMMENT '举报人ID',
    `report_type` TINYINT NOT NULL COMMENT '举报类型: 1-虚假信息 2-违禁品 3-价格异常 4-侵权 5-其他',
    `reason` VARCHAR(500) NOT NULL COMMENT '举报原因描述',
    `images` TEXT COMMENT '举报凭证图片URL，多个用逗号分隔',
    `status` TINYINT DEFAULT 0 COMMENT '处理状态: 0-待处理 1-处理中 2-已处理 3-已忽略',
    `handle_result` VARCHAR(500) DEFAULT NULL COMMENT '处理结果说明',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID（管理员）',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_reporter_id` (`reporter_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品举报表';

-- 验证字段是否添加成功
DESC `p_product`;
DESC `p_product_report`;

