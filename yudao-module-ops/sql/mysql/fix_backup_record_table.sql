-- ----------------------------
-- 修复 ops 模块数据库表结构
-- ----------------------------
-- 说明：此脚本用于修复已创建但字段不完整的表
-- 如果表不存在或字段已存在，请忽略相应的错误
-- ----------------------------

-- ========================================
-- 1. 修复 ops_backup_record 表
-- ========================================

-- 删除旧表并重新创建（推荐方式）
DROP TABLE IF EXISTS `ops_backup_record`;
CREATE TABLE `ops_backup_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `task_id` bigint NOT NULL COMMENT '任务 ID',
    `datasource_id` bigint NOT NULL COMMENT '数据源 ID',
    `backup_type` tinyint NOT NULL COMMENT '备份类型：1-全量备份, 2-增量备份, 3-差异备份',
    `backup_granularity` tinyint NOT NULL COMMENT '备份粒度：1-实例级别, 2-数据库级别, 3-表/集合级别',
    `backup_status` tinyint NOT NULL COMMENT '备份状态：1-进行中, 2-成功, 3-失败',
    `file_path` varchar(500) DEFAULT NULL COMMENT '备份文件路径',
    `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
    `backup_info` json DEFAULT NULL COMMENT '备份信息（JSON格式，包含备份的数据库、表等详细信息）',
    `start_time` datetime NOT NULL COMMENT '开始时间',
    `end_time` datetime DEFAULT NULL COMMENT '结束时间',
    `duration` int DEFAULT NULL COMMENT '耗时（秒）',
    `error_message` text DEFAULT NULL COMMENT '错误信息',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_task_id` (`task_id`) USING BTREE,
    KEY `idx_datasource_id` (`datasource_id`) USING BTREE,
    KEY `idx_backup_status` (`backup_status`) USING BTREE,
    KEY `idx_start_time` (`start_time`) USING BTREE,
    KEY `idx_tenant_id` (`tenant_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份记录表';

-- ========================================
-- 2. 修复 ops_backup_task 表
-- ========================================

-- 删除旧表并重新创建（推荐方式）
DROP TABLE IF EXISTS `ops_backup_task`;
CREATE TABLE `ops_backup_task` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `name` varchar(100) NOT NULL COMMENT '任务名称',
    `datasource_id` bigint NOT NULL COMMENT '数据源 ID',
    `file_config_id` bigint NOT NULL COMMENT '文件存储配置 ID',
    `backup_type` tinyint NOT NULL COMMENT '备份类型：1-全量备份, 2-增量备份, 3-差异备份',
    `backup_granularity` tinyint NOT NULL COMMENT '备份粒度：1-实例级别, 2-数据库级别, 3-表/集合级别',
    `backup_scope` varchar(2000) DEFAULT NULL COMMENT '备份范围（JSON格式，根据备份粒度存储不同内容）',
    `filename_pattern` varchar(200) NOT NULL COMMENT '文件名模式（支持占位符）',
    `cron_expression` varchar(100) NOT NULL COMMENT 'CRON 表达式',
    `retention_days` int NOT NULL DEFAULT 30 COMMENT '备份保留天数（0表示永久保留）',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-停止, 1-运行',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_datasource_id` (`datasource_id`) USING BTREE,
    KEY `idx_file_config_id` (`file_config_id`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE,
    KEY `idx_tenant_id` (`tenant_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份任务表';

-- ========================================
-- 3. 验证表结构
-- ========================================

-- 查看 ops_backup_record 表结构
DESC ops_backup_record;

-- 查看 ops_backup_task 表结构
DESC ops_backup_task;

-- 查看 ops_datasource_config 表结构
DESC ops_datasource_config;

select * from ops_backup_task