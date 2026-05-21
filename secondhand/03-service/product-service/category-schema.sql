-- 商品分类表结构
USE `secondhand_product`;

-- 创建商品分类表
CREATE TABLE IF NOT EXISTS `p_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0表示一级分类',
    `level` TINYINT DEFAULT 1 COMMENT '分类层级: 1-一级分类 2-二级分类',
    `sort_order` INT DEFAULT 0 COMMENT '排序值，数值越小越靠前',
    `icon` VARCHAR(200) DEFAULT NULL COMMENT '分类图标URL',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- 插入测试数据（可选）
INSERT INTO `p_category` (`id`, `name`, `parent_id`, `level`, `sort_order`, `icon`, `status`) VALUES
(1, '数码电子', 0, 1, 1, NULL, 1),
(2, '服装鞋包', 0, 1, 2, NULL, 1),
(3, '图书音像', 0, 1, 3, NULL, 1),
(4, '家居生活', 0, 1, 4, NULL, 1),
(5, '运动户外', 0, 1, 5, NULL, 1),
(6, '手机', 1, 2, 1, NULL, 1),
(7, '电脑', 1, 2, 2, NULL, 1),
(8, '平板', 1, 2, 3, NULL, 1);

-- 验证表结构
DESC `p_category`;

