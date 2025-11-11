# yudao-module-ops - 运维模块

## 📖 模块简介

yudao-module-ops 是芋道项目的运维管理模块，提供数据库备份、监控等运维相关功能。

当前版本主要功能：
- ✅ 多数据源配置管理（MySQL、MongoDB）
- ✅ 灵活的备份任务调度
- ✅ 多种连接方式（直连、Docker SSH隧道）
- ✅ 细粒度备份控制（实例/数据库/表级别）
- ✅ 集成文件存储系统
- ✅ 自动清理过期备份

## 🚀 快速开始

### 1. 执行数据库脚本

执行以下 SQL 脚本创建必要的数据表：

```bash
sql/mysql/ops_datasource_config.sql
sql/mysql/ops_backup_task.sql
sql/mysql/ops_backup_record.sql
```

### 2. 配置权限

在系统管理中添加以下权限：

- `ops:datasource-config:*` - 数据源配置管理
- `ops:backup-task:*` - 备份任务管理
- `ops:backup-record:*` - 备份记录查询

### 3. 创建数据源配置

通过 API 或管理界面创建数据源配置：

**MySQL 直连示例：**
```json
{
  "name": "生产数据库",
  "dbType": 1,
  "connectionType": 1,
  "config": {
    "host": "192.168.1.100",
    "port": 3306,
    "username": "root",
    "password": "password",
    "mysqldumpPath": "/usr/bin/mysqldump",
    "mysqlPath": "/usr/bin/mysql"
  },
  "status": 1
}
```

**MySQL Docker SSH 连接示例：**
```json
{
  "name": "Docker数据库",
  "dbType": 1,
  "connectionType": 2,
  "config": {
    "host": "192.168.1.100",
    "port": 3306,
    "username": "root",
    "password": "password",
    "sshHost": "192.168.1.100",
    "sshPort": 22,
    "sshUsername": "admin",
    "sshPassword": "sshpass",
    "containerName": "mysql-container",
    "mysqldumpPath": "/usr/bin/mysqldump",
    "mysqlPath": "/usr/bin/mysql"
  },
  "status": 1
}
```

### 4. 创建备份任务

```json
{
  "name": "每日备份",
  "datasourceId": 1,
  "backupType": 1,
  "backupGranularity": 2,
  "backupScope": "{\"databases\": [\"test_db\", \"prod_db\"]}",
  "cronExpression": "0 0 2 * * ?",
  "fileConfigId": 1,
  "filenamePattern": "{datasource}_{database}_{datetime}.sql.gz",
  "retentionDays": 30,
  "status": 1
}
```

## 📋 核心功能说明

### 数据源配置

支持的数据库类型：
- MySQL (dbType=1)
- MongoDB (dbType=2)
- 预留：PostgreSQL (dbType=3)、Redis (dbType=4)、Oracle (dbType=5)

支持的连接方式：
- 直连 (connectionType=1)：直接通过 IP/端口连接
- Docker SSH (connectionType=2)：通过 SSH 隧道连接到 Docker 容器

### 备份任务

**备份类型：**
- 全量备份 (backupType=1)
- 增量备份 (backupType=2) - 待实现
- 差异备份 (backupType=3) - 待实现

**备份粒度：**
- 实例级别 (backupGranularity=1)：备份整个数据库实例
- 数据库级别 (backupGranularity=2)：备份指定数据库
- 表级别 (backupGranularity=3)：备份指定表

**文件名模式占位符：**
- `{datasource}` - 数据源名称
- `{database}` - 数据库名称
- `{date}` - 日期（yyyyMMdd）
- `{time}` - 时间（HHmmss）
- `{datetime}` - 日期时间（yyyyMMdd_HHmmss）
- `{timestamp}` - 时间戳
- `{type}` - 备份类型
- `{ext}` - 文件扩展名

### 定时任务

DatabaseBackupJob 会定时执行所有启用的备份任务，并自动清理过期备份。

需要在系统管理 -> 定时任务中配置：
- 任务名称：DatabaseBackupJob
- CRON 表达式：根据需要配置（如：`0 0 2 * * ?` 每天凌晨2点执行）

## 🔧 技术架构

### 设计模式

- **策略模式**：ConnectionStrategy 支持多种连接方式
- **工厂模式**：DatabaseClientFactory 统一创建客户端
- **模板方法模式**：AbstractDatabaseClient 定义备份流程

### 核心类说明

- `DatabaseClient`：数据库客户端接口
- `BackupExecutor`：备份执行器，负责执行备份逻辑
- `DatabaseBackupJob`：定时任务，调度备份执行

## 📝 API 接口

### 数据源配置

- `POST /ops/datasource-config/create` - 创建数据源
- `PUT /ops/datasource-config/update` - 更新数据源
- `DELETE /ops/datasource-config/delete` - 删除数据源
- `GET /ops/datasource-config/get` - 获取数据源详情
- `GET /ops/datasource-config/page` - 分页查询数据源
- `GET /ops/datasource-config/test-connection` - 测试连接
- `GET /ops/datasource-config/get-database-list` - 获取数据库列表
- `GET /ops/datasource-config/get-table-list` - 获取表列表

### 备份任务

- `POST /ops/backup-task/create` - 创建备份任务
- `PUT /ops/backup-task/update` - 更新备份任务
- `DELETE /ops/backup-task/delete` - 删除备份任务
- `GET /ops/backup-task/get` - 获取任务详情
- `GET /ops/backup-task/page` - 分页查询任务
- `POST /ops/backup-task/execute` - 手动执行备份
- `PUT /ops/backup-task/start` - 启动任务
- `PUT /ops/backup-task/stop` - 停止任务

### 备份记录

- `GET /ops/backup-record/get` - 获取记录详情
- `GET /ops/backup-record/page` - 分页查询记录
- `GET /ops/backup-record/list-by-task` - 按任务查询记录
- `DELETE /ops/backup-record/delete` - 删除记录

## ⚠️ 注意事项

1. **权限配置**：确保数据库用户有足够的权限执行备份操作
2. **磁盘空间**：定期检查备份文件占用的磁盘空间
3. **网络安全**：使用 SSH 隧道时，确保 SSH 密钥或密码安全
4. **备份测试**：定期测试备份文件的可恢复性

## 🔮 后续规划

- [ ] 备份恢复功能
- [ ] 增量备份支持
- [ ] 备份文件加密
- [ ] 备份进度显示
- [ ] 邮件/钉钉通知
- [ ] 备份性能优化
- [ ] 更多数据库支持（PostgreSQL、Redis、Oracle）

