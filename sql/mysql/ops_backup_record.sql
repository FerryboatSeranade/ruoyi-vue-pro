-- ----------------------------
-- 3. 备份记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ops_backup_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint NOT NULL COMMENT '任务ID（逻辑关联 ops_backup_task.id）',
  `datasource_id` bigint NOT NULL COMMENT '数据源ID（逻辑关联 ops_datasource_config.id）',
  `backup_file_path` varchar(500) NOT NULL COMMENT '备份文件路径',
  `file_size` bigint DEFAULT 0 COMMENT '文件大小（字节）',
  `backup_status` tinyint NOT NULL COMMENT '备份状态：1-进行中, 2-成功, 3-失败',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `duration` int DEFAULT 0 COMMENT '耗时（秒）',
  `error_message` text COMMENT '错误信息',
  `backup_info` text COMMENT '备份详情JSON（包含备份的数据库、表等信息）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_datasource_id` (`datasource_id`),
  KEY `idx_backup_status` (`backup_status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份记录表';

