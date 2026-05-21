-- 交易服务数据库表结构
-- 数据库名: secondhand_trade

CREATE DATABASE IF NOT EXISTS `secondhand_trade` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `secondhand_trade`;

-- 订单表
CREATE TABLE IF NOT EXISTS `t_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品快照名称',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品快照图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '交易价格',
    `status` TINYINT DEFAULT 0 COMMENT '订单状态: 0-待支付 1-已支付待发货 2-已发货 3-已完成 4-已取消 5-售后中',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `delivery_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 售后申请表
CREATE TABLE IF NOT EXISTS `t_aftersale` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '售后ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称快照',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片快照',
    `order_price` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `refund_amount` DECIMAL(10,2) NOT NULL COMMENT '申请退款金额',
    `type` TINYINT NOT NULL COMMENT '售后类型: 1-仅退款 2-退货退款',
    `reason` VARCHAR(500) NOT NULL COMMENT '申请原因',
    `description` TEXT COMMENT '问题描述',
    `evidence_images` VARCHAR(1000) DEFAULT NULL COMMENT '凭证图片URL，多个用逗号分隔',
    `status` TINYINT DEFAULT 0 COMMENT '售后状态: 0-待处理 1-商家同意 2-商家拒绝 3-买家已退货 4-退款成功 5-退款失败 6-已取消',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '商家拒绝原因',
    `return_logistics_no` VARCHAR(100) DEFAULT NULL COMMENT '退货物流单号',
    `return_logistics_company` VARCHAR(100) DEFAULT NULL COMMENT '退货物流公司',
    `handle_time` DATETIME DEFAULT NULL COMMENT '商家处理时间',
    `refund_time` DATETIME DEFAULT NULL COMMENT '退款完成时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后申请表';
