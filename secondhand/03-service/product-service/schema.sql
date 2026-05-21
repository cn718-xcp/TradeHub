-- 商品服务数据库表结构
-- 数据库名: secondhand_product

CREATE DATABASE IF NOT EXISTS `secondhand_product` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `secondhand_product`;

-- 商品表
CREATE TABLE IF NOT EXISTS `p_product` (
    `id` BIGINT NOT NULL COMMENT '商品ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `title` VARCHAR(200) NOT NULL COMMENT '商品标题',
    `description` TEXT COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `stock` INT DEFAULT 1 COMMENT '库存',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图URL',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-已上架 2-已下架',
    `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态: 0-待AI审核 3-通过 4-拒绝',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '发布地点',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 插入测试数据（可选）
INSERT INTO `p_product` (`id`, `seller_id`, `category_id`, `title`, `description`, `price`, `original_price`, `stock`, `status`, `audit_status`, `view_count`, `location`) VALUES
(1, 1, 1, 'iPhone 13 Pro', '99新，无划痕，电池健康度95%', 4500.00, 7999.00, 1, 1, 3, 0, '北京'),
(2, 1, 2, 'MacBook Air M1', '使用半年，性能强劲，适合办公学习', 5500.00, 7999.00, 1, 1, 3, 0, '上海');
