-- 代码生成器 - 字段表增加字段属性列
-- 用于保存字段的 AUTO_INCREMENT、DEFAULT、UNIQUE 等重要属性

USE `ruoyi-vue-pro`;

-- 添加字段属性列
ALTER TABLE `infra_codegen_column` 
ADD COLUMN `auto_increment` BIT(1) NULL DEFAULT NULL COMMENT '是否自增' AFTER `ordinal_position`,
ADD COLUMN `default_value` VARCHAR(255) NULL DEFAULT NULL COMMENT '默认值' AFTER `auto_increment`,
ADD COLUMN `unique_key` BIT(1) NULL DEFAULT NULL COMMENT '是否唯一' AFTER `default_value`,
ADD COLUMN `extra` VARCHAR(255) NULL DEFAULT NULL COMMENT '额外属性' AFTER `unique_key`;

-- 说明
-- auto_increment: 从数据库 EXTRA 字段读取，包含 auto_increment 则为 true
-- default_value: 从数据库 COLUMN_DEFAULT 字段读取
-- unique_key: 从数据库 COLUMN_KEY 字段读取，值为 UNI 则为 true
-- extra: 从数据库 EXTRA 字段读取，如：on update current_timestamp

