-- ----------------------------
-- Table structure for ops_backup_task
-- ----------------------------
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

