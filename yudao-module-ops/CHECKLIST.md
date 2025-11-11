# Ops 模块部署检查清单

## 📋 部署前检查

### 环境准备
- [ ] Java 21 已安装
- [ ] Maven 3.6+ 已安装
- [ ] MySQL 8.0+ 已安装并运行
- [ ] Node.js 18+ 已安装（前端）
- [ ] npm 或 yarn 已安装（前端）

### 数据库准备
- [ ] 创建数据库（如果还没有）
- [ ] 数据库用户有足够权限
- [ ] 数据库连接信息已确认

---

## 🔧 后端部署检查

### 1. 代码检查
- [x] yudao-module-ops 模块已创建
- [x] pom.xml 配置正确
- [x] 主 pom.xml 已包含 ops 模块
- [x] yudao-server/pom.xml 已添加 ops 依赖
- [x] 所有 Java 文件编译通过
- [x] 没有 Bean 命名冲突

### 2. 数据库脚本执行
- [ ] 执行 ops_datasource_config.sql
- [ ] 执行 ops_backup_task.sql
- [ ] 执行 ops_backup_record.sql
- [ ] 执行 ops_dict_data.sql
- [ ] 执行 ops_menu.sql
- [ ] 验证所有表已创建
- [ ] 验证字典数据已插入
- [ ] 验证菜单已创建

### 3. 后端启动
- [ ] 编译项目：`mvn clean install -DskipTests`
- [ ] 启动后端：`cd yudao-server && mvn spring-boot:run`
- [ ] 检查启动日志无错误
- [ ] 访问 Swagger 文档：http://localhost:48080/admin-api/doc.html
- [ ] 验证 ops 模块接口已注册

---

## 🎨 前端部署检查

### 1. 文件检查
- [x] src/api/ops/types.ts 已创建
- [x] src/api/ops/datasource/index.ts 已创建
- [x] src/api/ops/backup/task.ts 已创建
- [x] src/api/ops/backup/record.ts 已创建
- [x] src/views/ops/datasource/index.vue 已创建
- [x] src/views/ops/datasource/DataSourceConfigForm.vue 已创建
- [x] src/views/ops/backup/task/index.vue 已创建
- [x] src/views/ops/backup/task/BackupTaskForm.vue 已创建
- [x] src/views/ops/backup/record/index.vue 已创建
- [x] 路由配置已添加

### 2. 前端启动
- [ ] 安装依赖：`cd yudao-ui-admin-vue3 && npm install`
- [ ] 启动前端：`npm run dev`
- [ ] 检查启动日志无错误
- [ ] 访问前端：http://localhost:80
- [ ] 验证登录功能正常

---

## 🔐 权限配置检查

### 1. 菜单检查
- [ ] 登录管理后台
- [ ] 进入 **系统管理 → 菜单管理**
- [ ] 验证 **运维管理** 一级菜单已创建
- [ ] 验证 **数据源配置** 二级菜单已创建
- [ ] 验证 **备份任务** 二级菜单已创建
- [ ] 验证 **备份记录** 二级菜单已创建

### 2. 权限检查
- [ ] 验证数据源配置权限已创建
  - [ ] ops:datasource-config:query
  - [ ] ops:datasource-config:create
  - [ ] ops:datasource-config:update
  - [ ] ops:datasource-config:delete
  - [ ] ops:datasource-config:test
- [ ] 验证备份任务权限已创建
  - [ ] ops:backup-task:query
  - [ ] ops:backup-task:create
  - [ ] ops:backup-task:update
  - [ ] ops:backup-task:delete
  - [ ] ops:backup-task:execute
  - [ ] ops:backup-task:start
  - [ ] ops:backup-task:stop
- [ ] 验证备份记录权限已创建
  - [ ] ops:backup-record:query
  - [ ] ops:backup-record:delete

### 3. 角色分配
- [ ] 进入 **系统管理 → 角色管理**
- [ ] 为管理员角色分配 ops 模块权限
- [ ] 验证权限生效

---

## 🧪 功能测试检查

### 1. 数据源配置测试
- [ ] 创建 MySQL 直连数据源
- [ ] 测试连接成功
- [ ] 获取数据库列表成功
- [ ] 获取表列表成功
- [ ] 编辑数据源成功
- [ ] 删除数据源成功

### 2. 备份任务测试
- [ ] 创建全量备份任务
- [ ] 创建数据库级别备份任务
- [ ] 创建表级别备份任务
- [ ] 手动执行备份成功
- [ ] 启动/停止任务成功
- [ ] 编辑任务成功
- [ ] 删除任务成功

### 3. 备份记录测试
- [ ] 查看备份记录列表
- [ ] 查看备份详情
- [ ] 按任务筛选记录
- [ ] 按状态筛选记录
- [ ] 删除备份记录成功

### 4. 定时任务测试
- [ ] 进入 **系统管理 → 定时任务**
- [ ] 验证 databaseBackupJob 已注册
- [ ] 配置 CRON 表达式
- [ ] 验证定时任务自动执行

---

## 📦 文件存储配置检查

### 1. 文件存储配置
- [ ] 进入 **基础设施 → 文件配置**
- [ ] 配置文件存储方式（本地/OSS/MinIO）
- [ ] 测试文件上传成功
- [ ] 验证备份文件可以保存

### 2. 备份文件验证
- [ ] 执行一次备份
- [ ] 验证备份文件已生成
- [ ] 验证文件大小正确
- [ ] 验证文件可以下载（如果支持）

---

## 🔍 性能和安全检查

### 1. 性能检查
- [ ] 数据源列表加载速度正常
- [ ] 备份任务列表加载速度正常
- [ ] 备份记录列表加载速度正常
- [ ] 备份执行时间合理
- [ ] 数据库查询性能正常

### 2. 安全检查
- [ ] 数据源密码不在日志中明文显示
- [ ] SSH 密码/密钥不在日志中明文显示
- [ ] 权限控制正常工作
- [ ] 租户隔离正常工作
- [ ] SQL 注入防护正常

---

## 📝 文档检查

### 1. 必读文档
- [x] README.md - 模块介绍
- [x] QUICK_START.md - 快速开始
- [x] DEPLOYMENT.md - 部署指南
- [x] API.md - API 文档

### 2. 参考文档
- [x] EXAMPLES.md - 配置示例
- [x] TESTING.md - 测试指南
- [x] TODO.md - 待办事项
- [x] SUMMARY.md - 完成情况总结

---

## ✅ 最终验收

### 功能验收
- [ ] 所有核心功能正常工作
- [ ] 所有页面可以正常访问
- [ ] 所有 API 接口正常响应
- [ ] 权限控制正常工作

### 性能验收
- [ ] 页面加载速度 < 2 秒
- [ ] API 响应时间 < 1 秒
- [ ] 备份执行时间合理

### 安全验收
- [ ] 无安全漏洞
- [ ] 敏感信息已加密
- [ ] 权限控制严格

### 文档验收
- [ ] 所有文档完整
- [ ] 文档内容准确
- [ ] 示例代码可运行

---

## 🎉 部署完成

恭喜！如果以上所有检查项都已完成，说明 yudao-module-ops 模块已经成功部署并可以投入使用了！

---

## 📞 遇到问题？

如果在部署过程中遇到问题，请：

1. 查看相关文档（QUICK_START.md、DEPLOYMENT.md）
2. 检查日志文件
3. 查看 TESTING.md 中的常见问题
4. 在 GitHub 上提交 Issue

---

## 🔄 后续维护

部署完成后，建议：

- [ ] 定期检查备份任务执行情况
- [ ] 定期清理过期备份文件
- [ ] 监控磁盘空间使用情况
- [ ] 定期测试备份文件可恢复性
- [ ] 关注模块更新和新功能

