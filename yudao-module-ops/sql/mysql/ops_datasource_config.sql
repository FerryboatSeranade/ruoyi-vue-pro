-- ----------------------------
-- Table structure for ops_datasource_config
-- ----------------------------
DROP TABLE IF EXISTS `ops_datasource_config`;
CREATE TABLE `ops_datasource_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `name` varchar(100) NOT NULL COMMENT '数据源名称',
    `db_type` tinyint NOT NULL COMMENT '数据库类型：1-MySQL, 2-MongoDB, 3-PostgreSQL, 4-Redis, 5-Oracle',
    `connection_type` tinyint NOT NULL COMMENT '连接方式：1-直连, 2-Docker SSH隧道',
    `config` json NOT NULL COMMENT '连接配置（JSON格式，根据 connection_type 存储不同的配置）',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_name` (`name`) USING BTREE,
    KEY `idx_tenant_id` (`tenant_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据源配置表';

