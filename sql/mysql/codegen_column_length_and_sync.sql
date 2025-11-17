-- ----------------------------
-- 代码生成器字段信息增强：添加字段长度、支持同步到数据库
-- ----------------------------

-- 1. 添加 column_length 字段到 infra_codegen_column 表
ALTER TABLE infra_codegen_column
ADD COLUMN column_length VARCHAR(50) DEFAULT NULL COMMENT '字段长度（如：50、10,2）' AFTER data_type;

-- 2. 从现有的 data_type 中提取长度信息并更新到 column_length
-- 例如：varchar(255) -> column_length = 255
--      decimal(10,2) -> column_length = 10,2
UPDATE infra_codegen_column
SET column_length = CASE
    -- 处理 varchar(n)、char(n)、int(n) 等单参数类型
    WHEN data_type REGEXP '\\([0-9]+\\)$' THEN
        SUBSTRING_INDEX(SUBSTRING_INDEX(data_type, '(', -1), ')', 1)
    -- 处理 decimal(m,n)、numeric(m,n) 等双参数类型
    WHEN data_type REGEXP '\\([0-9]+,[0-9]+\\)$' THEN
        SUBSTRING_INDEX(SUBSTRING_INDEX(data_type, '(', -1), ')', 1)
    ELSE NULL
END
WHERE data_type REGEXP '\\([0-9,]+\\)';

-- 3. 更新 data_type，移除长度信息，只保留基础类型
-- 例如：varchar(255) -> varchar
--      decimal(10,2) -> decimal
UPDATE infra_codegen_column
SET data_type = CASE
    WHEN data_type REGEXP '\\(' THEN
        SUBSTRING_INDEX(data_type, '(', 1)
    ELSE data_type
END
WHERE data_type REGEXP '\\(';

-- 4. 添加配置项：是否启用字段同步到数据库功能
INSERT INTO infra_config (category, name, config_key, value, type, visible, remark, creator, create_time, updater, update_time, deleted)
VALUES ('代码生成', '字段同步到数据库功能', 'codegen.sync.column.to.db.enabled', 'true', 1, 1, 
        '是否启用字段同步到数据库功能（true-启用，false-禁用）', '1', NOW(), '1', NOW(), 0)
ON DUPLICATE KEY UPDATE
    value = 'true',
    update_time = NOW();

