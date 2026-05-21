-- 库存操作测试数据准备
USE `secondhand_product`;

-- 插入一个库存充足的商品用于测试
INSERT INTO `p_product` (`id`, `seller_id`, `category_id`, `title`, `description`, `price`, `original_price`, `stock`, `status`, `audit_status`, `view_count`, `location`) 
VALUES (100, 1, 1, '测试商品-库存充足', '用于测试扣减库存操作', 99.00, 199.00, 100, 1, 3, 0, '北京')
ON DUPLICATE KEY UPDATE stock = 100;

-- 插入一个库存为0的商品用于测试超卖
INSERT INTO `p_product` (`id`, `seller_id`, `category_id`, `title`, `description`, `price`, `original_price`, `stock`, `status`, `audit_status`, `view_count`, `location`) 
VALUES (101, 1, 1, '测试商品-无库存', '用于测试库存不足场景', 50.00, 100.00, 0, 1, 3, 0, '上海')
ON DUPLICATE KEY UPDATE stock = 0;

-- 查看当前所有商品库存情况
SELECT id, title, stock, status FROM p_product WHERE id IN (1, 2, 100, 101);
