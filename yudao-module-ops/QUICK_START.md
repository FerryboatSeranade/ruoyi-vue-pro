# Ops 模块快速开始指南

## 📋 概述

本文档提供 yudao-module-ops（运维管理模块）的快速部署和使用指南。

---

## 🚀 快速部署（5 分钟）

### 步骤 1：执行数据库脚本

按以下顺序执行 SQL 脚本：

```bash
# 1. 创建数据源配置表
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_datasource_config.sql

# 2. 创建备份任务表
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_backup_task.sql

# 3. 创建备份记录表
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_backup_record.sql

# 4. 初始化字典数据
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_dict_data.sql

# 5. 初始化菜单和权限
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_menu.sql
```

### 步骤 2：启动后端应用

```bash
# 编译项目
mvn clean install -DskipTests

# 启动后端
cd yudao-server
mvn spring-boot:run
```

### 步骤 3：启动前端应用

```bash
cd yudao-ui-admin-vue3
npm install
npm run dev
```

### 步骤 4：访问系统

1. 打开浏览器访问：`http://localhost:80`
2. 使用管理员账号登录（默认：admin/admin123）
3. 在左侧菜单中找到 **运维管理** 模块

---

## 📖 功能使用指南

### 1. 配置数据源

**路径**：运维管理 → 数据源配置

**操作步骤**：
1. 点击 **新增** 按钮
2. 填写数据源信息：
   - 数据源名称：如 "生产环境MySQL"
   - 数据库类型：选择 MySQL 或 MongoDB
   - 连接方式：选择直连或 Docker SSH 隧道
3. 根据连接方式填写配置：
   - **直连**：填写主机、端口、用户名、密码
   - **Docker SSH 隧道**：填写 SSH 主机、端口、用户名、密码/密钥，以及容器名称
4. 点击 **测试连接** 验证配置
5. 点击 **确定** 保存

### 2. 创建备份任务

**路径**：运维管理 → 备份任务

**操作步骤**：
1. 点击 **新增** 按钮
2. 填写任务信息：
   - 任务名称：如 "每日全量备份"
   - 数据源：选择已配置的数据源
   - 备份类型：全量备份/增量备份/差异备份
   - 备份粒度：实例级别/数据库级别/表级别
3. 配置备份范围：
   - 选择要备份的数据库
   - 选择要备份的表（如果是表级别）
   - 配置排除项（可选）
4. 配置调度：
   - CRON 表达式：如 `0 0 2 * * ?`（每天凌晨 2 点）
5. 配置存储：
   - 文件存储配置：选择文件存储方式
   - 文件命名规则：如 `backup_{datasource}_{date}_{time}`
   - 保留天数：如 30 天
6. 点击 **确定** 保存

### 3. 查看备份记录

**路径**：运维管理 → 备份记录

**功能**：
- 查看所有备份记录
- 按任务、状态、时间筛选
- 查看备份详情（文件大小、耗时、备份信息）
- 下载备份文件
- 删除过期备份

---

## 🔧 高级配置

### 配置定时任务

系统已自动注册定时任务 `databaseBackupJob`，您可以在 **系统管理 → 定时任务** 中查看和管理。

### 配置文件存储

在 **基础设施 → 文件配置** 中配置文件存储方式：
- 本地存储
- 阿里云 OSS
- 腾讯云 COS
- 七牛云
- MinIO

### 配置权限

在 **系统管理 → 角色管理** 中为角色分配权限：
- `ops:datasource-config:*` - 数据源配置管理
- `ops:backup-task:*` - 备份任务管理
- `ops:backup-record:*` - 备份记录查询

---

## ⚠️ 注意事项

1. **数据库权限**：确保数据库用户有足够的权限执行备份操作
2. **磁盘空间**：定期检查备份文件占用的磁盘空间
3. **网络安全**：使用 SSH 隧道时，确保 SSH 密钥或密码安全
4. **备份测试**：定期测试备份文件的可恢复性
5. **定时任务**：确保定时任务服务正常运行

---

## 🐛 常见问题

### Q1: 备份任务执行失败？
**A**: 检查以下几点：
- 数据源配置是否正确
- 数据库用户权限是否足够
- 网络连接是否正常
- 磁盘空间是否充足

### Q2: 无法连接到 Docker 容器？
**A**: 检查以下几点：
- SSH 连接信息是否正确
- 容器名称是否正确
- 容器是否正在运行
- 防火墙是否允许 SSH 连接

### Q3: 备份文件在哪里？
**A**: 备份文件存储在配置的文件存储系统中，可以在备份记录中查看文件路径并下载。

---

## 📞 技术支持

如有问题，请联系：
- 项目地址：https://github.com/YunaiV/ruoyi-vue-pro
- 文档地址：https://doc.iocoder.cn

