-- ============================================
-- 管理员功能测试数据准备脚本
-- ============================================

USE `secondhand_user`;

-- 1. 确保有测试用户数据
-- 如果user_account表为空，插入测试数据
INSERT INTO `user_account` (`phone`, `password`, `status`) VALUES
('13800138000', '123456', 1),
('13800138001', '123456', 1),
('13800138002', '123456', 0); -- 这个用户已被封禁

-- 2. 为测试用户添加扩展信息
INSERT INTO `user_info` (`user_id`, `nickname`, `avatar`, `introduction`, `real_name`, `id_card`, `credit_score`) VALUES
(1, '测试用户1', 'https://example.com/avatar1.jpg', '我是测试用户1', '张三', '110101199001011234', 100),
(2, '测试用户2', 'https://example.com/avatar2.jpg', '我是测试用户2', '李四', '110101199002021234', 95),
(3, '违规用户', 'https://example.com/avatar3.jpg', '经常违规的用户', '王五', '110101199003031234', 60)
ON DUPLICATE KEY UPDATE 
    nickname = VALUES(nickname),
    avatar = VALUES(avatar),
    introduction = VALUES(introduction);

-- 3. 查询验证数据
SELECT * FROM user_account ORDER BY id;
SELECT * FROM user_info ORDER BY id;
