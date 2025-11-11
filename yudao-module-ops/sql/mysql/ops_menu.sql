-- ----------------------------
-- 菜单和权限配置
-- ----------------------------

-- 一级菜单：运维管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('运维管理', '', 1, 100, 0, '/ops', 'ep:monitor', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 获取刚插入的一级菜单 ID（需要手动替换 @ops_menu_id）
SET @ops_menu_id = LAST_INSERT_ID();

-- 二级菜单：数据源配置
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('数据源配置', '', 2, 1, @ops_menu_id, 'datasource', 'ep:connection', 'ops/datasource/index', 'OpsDataSourceConfig', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @datasource_menu_id = LAST_INSERT_ID();

-- 数据源配置权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('数据源配置查询', 'ops:datasource-config:query', 3, 1, @datasource_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('数据源配置创建', 'ops:datasource-config:create', 3, 2, @datasource_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('数据源配置更新', 'ops:datasource-config:update', 3, 3, @datasource_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('数据源配置删除', 'ops:datasource-config:delete', 3, 4, @datasource_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('数据源配置测试', 'ops:datasource-config:test', 3, 5, @datasource_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 二级菜单：备份任务
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('备份任务', '', 2, 2, @ops_menu_id, 'backup-task', 'ep:document-copy', 'ops/backup/task/index', 'OpsBackupTask', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @backup_task_menu_id = LAST_INSERT_ID();

-- 备份任务权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('备份任务查询', 'ops:backup-task:query', 3, 1, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务创建', 'ops:backup-task:create', 3, 2, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务更新', 'ops:backup-task:update', 3, 3, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务删除', 'ops:backup-task:delete', 3, 4, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务执行', 'ops:backup-task:execute', 3, 5, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务启动', 'ops:backup-task:start', 3, 6, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份任务停止', 'ops:backup-task:stop', 3, 7, @backup_task_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 二级菜单：备份记录
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('备份记录', '', 2, 3, @ops_menu_id, 'backup-record', 'ep:document', 'ops/backup/record/index', 'OpsBackupRecord', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @backup_record_menu_id = LAST_INSERT_ID();

-- 备份记录权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('备份记录查询', 'ops:backup-record:query', 3, 1, @backup_record_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('备份记录删除', 'ops:backup-record:delete', 3, 2, @backup_record_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

