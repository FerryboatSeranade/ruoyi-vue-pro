-- ----------------------------
-- Ops 模块 - 字典数据
-- ----------------------------

-- 数据库类型字典
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`) 
VALUES (NULL, '数据库类型', 'ops_database_type', 0, 'Ops 模块 - 数据库类型', '1', NOW(), '1', NOW(), b'0', NULL);

SET @dict_type_id = LAST_INSERT_ID();

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, 'MySQL', '1', 'ops_database_type', 0, 'primary', '', 'MySQL 数据库', '1', NOW(), '1', NOW(), b'0'),
(2, 'MongoDB', '2', 'ops_database_type', 0, 'success', '', 'MongoDB 数据库', '1', NOW(), '1', NOW(), b'0'),
(3, 'PostgreSQL', '3', 'ops_database_type', 0, 'info', '', 'PostgreSQL 数据库', '1', NOW(), '1', NOW(), b'0'),
(4, 'Redis', '4', 'ops_database_type', 0, 'warning', '', 'Redis 数据库', '1', NOW(), '1', NOW(), b'0'),
(5, 'Oracle', '5', 'ops_database_type', 0, 'danger', '', 'Oracle 数据库', '1', NOW(), '1', NOW(), b'0');

-- 连接方式字典
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`) 
VALUES (NULL, '连接方式', 'ops_connection_type', 0, 'Ops 模块 - 连接方式', '1', NOW(), '1', NOW(), b'0', NULL);

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '直连', '1', 'ops_connection_type', 0, 'primary', '', '直接连接数据库', '1', NOW(), '1', NOW(), b'0'),
(2, 'Docker SSH', '2', 'ops_connection_type', 0, 'success', '', '通过 SSH 连接 Docker 容器', '1', NOW(), '1', NOW(), b'0');

-- 备份类型字典
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`) 
VALUES (NULL, '备份类型', 'ops_backup_type', 0, 'Ops 模块 - 备份类型', '1', NOW(), '1', NOW(), b'0', NULL);

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '全量备份', '1', 'ops_backup_type', 0, 'primary', '', '备份所有数据', '1', NOW(), '1', NOW(), b'0'),
(2, '增量备份', '2', 'ops_backup_type', 0, 'success', '', '只备份变化的数据', '1', NOW(), '1', NOW(), b'0'),
(3, '差异备份', '3', 'ops_backup_type', 0, 'info', '', '备份与上次全量备份的差异', '1', NOW(), '1', NOW(), b'0');

-- 备份粒度字典
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`) 
VALUES (NULL, '备份粒度', 'ops_backup_granularity', 0, 'Ops 模块 - 备份粒度', '1', NOW(), '1', NOW(), b'0', NULL);

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '实例级别', '1', 'ops_backup_granularity', 0, 'primary', '', '备份整个数据库实例', '1', NOW(), '1', NOW(), b'0'),
(2, '数据库级别', '2', 'ops_backup_granularity', 0, 'success', '', '备份指定的数据库', '1', NOW(), '1', NOW(), b'0'),
(3, '表级别', '3', 'ops_backup_granularity', 0, 'info', '', '备份指定的表', '1', NOW(), '1', NOW(), b'0');

-- 备份状态字典
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `deleted_time`) 
VALUES (NULL, '备份状态', 'ops_backup_status', 0, 'Ops 模块 - 备份状态', '1', NOW(), '1', NOW(), b'0', NULL);

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '运行中', '1', 'ops_backup_status', 0, 'warning', '', '备份任务正在执行', '1', NOW(), '1', NOW(), b'0'),
(2, '成功', '2', 'ops_backup_status', 0, 'success', '', '备份任务执行成功', '1', NOW(), '1', NOW(), b'0'),
(3, '失败', '3', 'ops_backup_status', 0, 'danger', '', '备份任务执行失败', '1', NOW(), '1', NOW(), b'0');

