-- ----------------------------
-- ops 模块 - 数据库备份相关表
-- 表名前缀: ops_
-- 注意: 所有表均不使用外键约束，使用逻辑关联
-- ----------------------------

-- ----------------------------
-- 1. 数据源配置表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `ops_datasource_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '数据源名称',
  `db_type` tinyint NOT NULL COMMENT '数据库类型：1-MySQL, 2-MongoDB',
  `connection_type` tinyint NOT NULL COMMENT '连接方式：1-直连, 2-Docker容器',
  `config` text NOT NULL COMMENT '连接配置JSON（包含host/port/username/password等）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_db_type` (`db_type`),
  KEY `idx_status` (`status`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据源配置表';

