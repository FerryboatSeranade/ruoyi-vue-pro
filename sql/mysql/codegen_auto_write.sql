-- ----------------------------
-- 代码生成自动写入功能 - 配置项
-- Author: AI Assistant
-- Date: 2025-11-16
-- Description: 支持代码生成后直接写入项目目录，无需手动解压ZIP
-- ----------------------------

-- 1. 在 infra_config 表中新增代码生成配置项
INSERT INTO `infra_config` (`category`, `type`, `name`, `config_key`, `value`, `visible`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('codegen', 2, '代码生成-后端项目路径', 'codegen.project.backend.path', '', b'1', '后端项目根目录的绝对路径，例如：/Users/xxx/code/ruoyi-vue-pro 或 C:\\Users\\xxx\\code\\ruoyi-vue-pro', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-前端项目路径', 'codegen.project.frontend.path', '', b'1', '前端项目根目录的绝对路径，例如：/Users/xxx/code/yudao-ui-admin-vue3 或 C:\\Users\\xxx\\code\\yudao-ui-admin-vue3', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-自动写入开关', 'codegen.auto.write.enabled', 'false', b'1', '是否启用代码生成后自动写入项目功能，true-启用，false-禁用（默认）', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-备份开关', 'codegen.backup.enabled', 'true', b'1', '覆盖已存在文件时是否自动备份，true-启用（默认），false-禁用', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-备份目录', 'codegen.backup.dir', '', b'1', '备份文件存放目录，为空则使用系统临时目录', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-自动执行SQL开关', 'codegen.auto.execute.sql.enabled', 'false', b'1', '是否自动执行生成的菜单和权限SQL，true-启用，false-禁用（默认）', '1', NOW(), '1', NOW(), b'0'),
('codegen', 2, '代码生成-自动添加错误码开关', 'codegen.auto.add.error.code.enabled', 'true', b'1', '是否自动添加错误码到ErrorCodeConstants，true-启用（默认），false-禁用', '1', NOW(), '1', NOW(), b'0');

-- 2. 说明文档
-- 配置说明：
-- 1. codegen.project.backend.path: 后端项目根路径
--    - Windows示例: C:\Users\Administrator\code\ruoyi-vue-pro
--    - Linux/Mac示例: /Users/admin/code/ruoyi-vue-pro
--    - 注意：路径必须是绝对路径，不能使用相对路径
--
-- 2. codegen.project.frontend.path: 前端项目根路径
--    - Windows示例: C:\Users\Administrator\code\yudao-ui-admin-vue3
--    - Linux/Mac示例: /Users/admin/code/yudao-ui-admin-vue3
--    - 注意：如果前端项目在后端项目的子目录中，也需要配置完整路径
--
-- 3. codegen.auto.write.enabled: 自动写入开关
--    - true: 启用自动写入功能，生成代码后可选择直接写入项目
--    - false: 禁用自动写入功能，只能下载ZIP包（默认，更安全）
--
-- 4. codegen.backup.enabled: 备份开关
--    - true: 覆盖文件前自动备份原文件（默认，推荐）
--    - false: 直接覆盖，不备份（不推荐）
--
-- 5. codegen.backup.dir: 备份目录
--    - 为空: 使用系统临时目录 + .yudao/codegen/backup
--    - 自定义: 指定备份目录的绝对路径
--
-- 6. codegen.auto.execute.sql.enabled: 自动执行SQL开关
--    - true: 自动执行生成的菜单和权限SQL
--    - false: 不自动执行，需要手动执行（默认，更安全）
--
-- 7. codegen.auto.add.error.code.enabled: 自动添加错误码开关
--    - true: 自动添加错误码到ErrorCodeConstants.java（默认，推荐）
--    - false: 不自动添加，需要手动添加

-- 使用流程：
-- 1. 首次使用前，在【基础设施 -> 参数配置】中配置项目路径
-- 2. 启用自动写入开关（可选，默认关闭）
-- 3. 在代码生成页面，点击"生成代码"按钮
-- 4. 选择输出方式：
--    - 下载ZIP：传统方式，下载压缩包
--    - 直接写入项目：自动写入到配置的项目路径
--    - 预览后写入：先预览代码，确认后再写入
-- 5. 如果有文件冲突，会弹出冲突处理对话框：
--    - 跳过：保留原文件，不覆盖
--    - 覆盖：直接覆盖原文件
--    - 备份后覆盖：先备份原文件，再覆盖（推荐）
-- 6. 如果启用了自动执行SQL，会自动创建菜单和权限

-- 安全提示：
-- 1. 建议在开发环境使用，生产环境禁用自动写入功能
-- 2. 首次使用建议先预览代码，确认无误后再写入
-- 3. 建议启用备份功能，避免误覆盖重要文件
-- 4. 自动执行SQL功能谨慎使用，建议先预览SQL再手动执行
-- 5. 定期清理备份目录，避免占用过多磁盘空间

-- 权限说明：
-- 需要确保应用程序对配置的项目路径有读写权限
-- Windows: 确保用户对目录有完全控制权限
-- Linux/Mac: 确保用户对目录有rwx权限

-- 故障排查：
-- 1. 如果提示"项目路径未配置"，请检查 infra_config 表中的配置
-- 2. 如果提示"无权限写入"，请检查目录权限
-- 3. 如果提示"路径不存在"，请检查路径是否正确
-- 4. 如果写入失败，请查看应用日志获取详细错误信息

-- 回滚说明：
-- 如果需要禁用此功能，执行以下SQL：
-- UPDATE infra_config SET value = 'false' WHERE config_key = 'codegen.auto.write.enabled';
-- 如果需要完全删除配置，执行以下SQL：
-- DELETE FROM infra_config WHERE config_key LIKE 'codegen.%';

