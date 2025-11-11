# Ops 模块部署指南

## 📋 概述

本文档提供 yudao-module-ops（运维管理模块）的完整部署指南，包括后端和前端的配置步骤。

---

## 🔧 后端部署

### 1. 数据库初始化

按顺序执行以下 SQL 脚本：

```bash
# 1. 创建数据源配置表
yudao-module-ops/sql/mysql/ops_datasource_config.sql

# 2. 创建备份任务表
yudao-module-ops/sql/mysql/ops_backup_task.sql

# 3. 创建备份记录表
yudao-module-ops/sql/mysql/ops_backup_record.sql

# 4. 初始化字典数据
yudao-module-ops/sql/mysql/ops_dict_data.sql
```

### 2. 模块集成

在 `yudao-server/pom.xml` 中添加 ops 模块依赖（如果还没有添加）：

```xml
<dependency>
    <groupId>cn.iocoder.boot</groupId>
    <artifactId>yudao-module-ops</artifactId>
    <version>${revision}</version>
</dependency>
```

### 3. 配置权限

在系统管理 -> 菜单管理中添加以下权限：

#### 数据源配置权限
- `ops:datasource-config:query` - 查询数据源配置
- `ops:datasource-config:create` - 创建数据源配置
- `ops:datasource-config:update` - 更新数据源配置
- `ops:datasource-config:delete` - 删除数据源配置
- `ops:datasource-config:test` - 测试数据源连接

#### 备份任务权限
- `ops:backup-task:query` - 查询备份任务
- `ops:backup-task:create` - 创建备份任务
- `ops:backup-task:update` - 更新备份任务
- `ops:backup-task:delete` - 删除备份任务
- `ops:backup-task:execute` - 执行备份任务

#### 备份记录权限
- `ops:backup-record:query` - 查询备份记录
- `ops:backup-record:delete` - 删除备份记录

### 4. 配置定时任务

在系统管理 -> 定时任务中创建备份任务：

- **任务处理器**: `databaseBackupJob`
- **CRON 表达式**: `0 0 2 * * ?` （每天凌晨2点执行）
- **状态**: 开启

---

## 🎨 前端部署

### 1. 文件结构

前端文件已创建在以下位置：

```
yudao-ui-admin-vue3/
├── src/
│   ├── api/ops/                      # API 接口
│   │   ├── types.ts                  # TypeScript 类型定义
│   │   ├── datasource/index.ts       # 数据源配置 API
│   │   └── backup/
│   │       ├── task.ts               # 备份任务 API
│   │       └── record.ts             # 备份记录 API
│   └── views/ops/                    # 页面组件
│       ├── datasource/
│       │   ├── index.vue             # 数据源配置列表
│       │   └── DataSourceConfigForm.vue  # 数据源配置表单
│       └── backup/
│           ├── task/
│           │   ├── index.vue         # 备份任务列表
│           │   └── BackupTaskForm.vue    # 备份任务表单
│           └── record/
│               └── index.vue         # 备份记录列表
```

### 2. 路由配置

路由已自动添加到 `src/router/modules/remaining.ts`，包含以下页面：

- `/ops/datasource` - 数据源配置
- `/ops/backup/task` - 备份任务
- `/ops/backup/record` - 备份记录

### 3. 字典配置

字典数据已通过 SQL 脚本自动导入，包含以下字典类型：

- `ops_database_type` - 数据库类型
- `ops_connection_type` - 连接方式
- `ops_backup_type` - 备份类型
- `ops_backup_granularity` - 备份粒度
- `ops_backup_status` - 备份状态

---

## 🚀 使用流程

### 1. 配置数据源

1. 进入 **运维管理 -> 数据源配置**
2. 点击 **新增** 按钮
3. 填写数据源信息：
   - 配置名称
   - 数据库类型（MySQL / MongoDB）
   - 连接方式（直连 / Docker SSH）
   - 连接配置（根据类型和方式不同）
4. 点击 **测试连接** 验证配置
5. 保存配置

### 2. 创建备份任务

1. 进入 **运维管理 -> 备份任务**
2. 点击 **新增** 按钮
3. 配置备份任务：
   - 任务名称
   - 选择数据源
   - 备份类型（全量/增量/差异）
   - 备份粒度（实例/数据库/表）
   - 备份范围（根据粒度选择）
   - CRON 表达式
   - 保留天数
4. 保存任务

### 3. 查看备份记录

1. 进入 **运维管理 -> 备份记录**
2. 可以按任务、数据源、状态、时间筛选
3. 点击 **详情** 查看备份详细信息
4. 查看备份文件大小、耗时、错误信息等

---

## ⚙️ 配置说明

### MySQL 直连配置示例

```json
{
  "host": "localhost",
  "port": 3306,
  "username": "root",
  "password": "password"
}
```

### MySQL Docker SSH 配置示例

```json
{
  "sshHost": "192.168.1.100",
  "sshPort": 22,
  "sshUsername": "root",
  "sshPassword": "ssh_password",
  "containerName": "mysql_container",
  "username": "root",
  "password": "mysql_password"
}
```

### MongoDB 直连配置示例

```json
{
  "host": "localhost",
  "port": 27017,
  "username": "admin",
  "password": "password",
  "authDatabase": "admin"
}
```

---

## 📝 注意事项

1. **权限配置**: 确保为相应角色分配了 ops 模块的权限
2. **定时任务**: 定时任务需要手动在系统管理中配置并启用
3. **备份文件**: 备份文件默认存储在本地，建议配置文件存储服务
4. **SSH 连接**: Docker SSH 方式需要确保 SSH 服务可访问
5. **数据库权限**: 确保配置的数据库用户有足够的备份权限

---

## 🔍 故障排查

### 连接测试失败

1. 检查网络连通性
2. 验证用户名密码
3. 确认数据库服务正在运行
4. 检查防火墙设置

### 备份任务执行失败

1. 查看备份记录中的错误信息
2. 检查数据源配置是否正确
3. 验证备份范围配置
4. 确认磁盘空间充足

### 前端页面无法访问

1. 确认路由配置正确
2. 检查权限是否分配
3. 清除浏览器缓存
4. 检查前端控制台错误

---

## 📞 技术支持

如有问题，请查看：
- 项目文档
- 错误日志
- 备份记录详情中的错误信息

