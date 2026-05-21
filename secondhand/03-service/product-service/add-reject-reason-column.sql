-- 为商品表添加驳回原因字段
USE secondhand_product;

ALTER TABLE p_product 
ADD COLUMN reject_reason VARCHAR(500) DEFAULT NULL COMMENT '审核驳回原因' AFTER audit_status;

-- 验证字段是否添加成功
DESC p_product;
