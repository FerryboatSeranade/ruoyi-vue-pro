-- ----------------------------
-- 2. 备份任务表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ops_backup_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '任务名称',
  `datasource_id` bigint NOT NULL COMMENT '数据源ID（逻辑关联 ops_datasource_config.id）',
  `file_config_id` bigint NOT NULL COMMENT '文件存储配置ID（逻辑关联 infra_file_config.id）',
  `backup_type` tinyint NOT NULL DEFAULT 1 COMMENT '备份类型：1-全量, 2-增量, 3-差异',
  `backup_granularity` tinyint NOT NULL DEFAULT 1 COMMENT '备份粒度：1-实例, 2-数据库, 3-表/集合',
  `backup_scope` text COMMENT '备份范围JSON（根据粒度存储不同内容）',
  `filename_pattern` varchar(200) NOT NULL COMMENT '文件名模式（支持占位符）',
  `cron_expression` varchar(100) NOT NULL COMMENT 'CRON表达式',
  `retention_days` int NOT NULL DEFAULT 7 COMMENT '保留天数（0表示永久保留）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-停止, 1-运行',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_datasource_id` (`datasource_id`),
  KEY `idx_file_config_id` (`file_config_id`),
  KEY `idx_status` (`status`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份任务表';

