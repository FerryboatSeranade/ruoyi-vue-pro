# Ops 模块配置示例

## 📋 概述

本文档提供 yudao-module-ops 模块的各种配置示例，帮助您快速上手。

---

## 🔌 数据源配置示例

### 示例 1：MySQL 直连配置

```json
{
  "name": "生产环境MySQL主库",
  "dbType": 1,
  "connectionType": 1,
  "config": {
    "host": "192.168.1.100",
    "port": 3306,
    "username": "backup_user",
    "password": "SecurePassword123!",
    "database": "mysql"
  },
  "status": 1,
  "remark": "生产环境MySQL主库，用于全量备份"
}
```

### 示例 2：MongoDB 直连配置

```json
{
  "name": "生产环境MongoDB",
  "dbType": 2,
  "connectionType": 1,
  "config": {
    "host": "192.168.1.101",
    "port": 27017,
    "username": "admin",
    "password": "MongoPassword123!",
    "database": "admin",
    "authDatabase": "admin"
  },
  "status": 1,
  "remark": "生产环境MongoDB，用于文档数据备份"
}
```

### 示例 3：Docker MySQL SSH 隧道配置

```json
{
  "name": "Docker容器MySQL",
  "dbType": 1,
  "connectionType": 2,
  "config": {
    "sshHost": "192.168.1.200",
    "sshPort": 22,
    "sshUsername": "root",
    "sshPassword": "SshPassword123!",
    "containerName": "mysql-prod",
    "dbPort": 3306,
    "dbUsername": "root",
    "dbPassword": "DbPassword123!",
    "database": "mysql"
  },
  "status": 1,
  "remark": "Docker容器中的MySQL，通过SSH隧道连接"
}
```

### 示例 4：Docker MongoDB SSH 隧道配置（使用密钥）

```json
{
  "name": "Docker容器MongoDB",
  "dbType": 2,
  "connectionType": 2,
  "config": {
    "sshHost": "192.168.1.201",
    "sshPort": 22,
    "sshUsername": "deploy",
    "sshPrivateKey": "-----BEGIN RSA PRIVATE KEY-----\nMIIEpAIBAAKCAQEA...\n-----END RSA PRIVATE KEY-----",
    "containerName": "mongodb-prod",
    "dbPort": 27017,
    "dbUsername": "admin",
    "dbPassword": "MongoPassword123!",
    "database": "admin"
  },
  "status": 1,
  "remark": "Docker容器中的MongoDB，使用SSH密钥认证"
}
```

---

## 📦 备份任务配置示例

### 示例 1：MySQL 全量备份（实例级别）

```json
{
  "name": "MySQL每日全量备份",
  "datasourceId": 1,
  "backupType": 1,
  "backupGranularity": 1,
  "databases": null,
  "tables": null,
  "excludeDatabases": ["information_schema", "performance_schema", "mysql", "sys"],
  "excludeTables": null,
  "cronExpression": "0 0 2 * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "mysql_full_{datasource}_{date}_{time}.sql",
  "retentionDays": 30,
  "compress": true,
  "status": 1,
  "remark": "每天凌晨2点执行MySQL全量备份，排除系统数据库"
}
```

### 示例 2：MySQL 数据库级别备份

```json
{
  "name": "业务数据库备份",
  "datasourceId": 1,
  "backupType": 1,
  "backupGranularity": 2,
  "databases": ["app_db", "user_db", "order_db"],
  "tables": null,
  "excludeDatabases": null,
  "excludeTables": null,
  "cronExpression": "0 0 3 * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "mysql_business_{date}_{time}.sql",
  "retentionDays": 60,
  "compress": true,
  "status": 1,
  "remark": "每天凌晨3点备份业务数据库"
}
```

### 示例 3：MySQL 表级别备份

```json
{
  "name": "重要表备份",
  "datasourceId": 1,
  "backupType": 1,
  "backupGranularity": 3,
  "databases": null,
  "tables": {
    "app_db": ["users", "orders", "payments"],
    "user_db": ["user_info", "user_profile"]
  },
  "excludeDatabases": null,
  "excludeTables": null,
  "cronExpression": "0 */6 * * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "mysql_important_tables_{date}_{time}.sql",
  "retentionDays": 90,
  "compress": true,
  "status": 1,
  "remark": "每6小时备份一次重要表"
}
```

### 示例 4：MongoDB 全量备份

```json
{
  "name": "MongoDB每日备份",
  "datasourceId": 2,
  "backupType": 1,
  "backupGranularity": 1,
  "databases": null,
  "tables": null,
  "excludeDatabases": ["admin", "local", "config"],
  "excludeTables": null,
  "cronExpression": "0 30 2 * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "mongodb_full_{datasource}_{date}_{time}.archive",
  "retentionDays": 30,
  "compress": true,
  "status": 1,
  "remark": "每天凌晨2:30执行MongoDB全量备份"
}
```

### 示例 5：MongoDB 集合级别备份

```json
{
  "name": "MongoDB重要集合备份",
  "datasourceId": 2,
  "backupType": 1,
  "backupGranularity": 3,
  "databases": null,
  "tables": {
    "app_db": ["users", "orders", "products"],
    "log_db": ["access_logs"]
  },
  "excludeDatabases": null,
  "excludeTables": null,
  "cronExpression": "0 0 */4 * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "mongodb_collections_{date}_{time}.archive",
  "retentionDays": 60,
  "compress": true,
  "status": 1,
  "remark": "每4小时备份一次重要集合"
}
```

---

## ⏰ CRON 表达式示例

### 常用 CRON 表达式

```
# 每天凌晨2点执行
0 0 2 * * ?

# 每天凌晨2点30分执行
0 30 2 * * ?

# 每6小时执行一次
0 0 */6 * * ?

# 每4小时执行一次
0 0 */4 * * ?

# 每周日凌晨3点执行
0 0 3 ? * SUN

# 每月1号凌晨4点执行
0 0 4 1 * ?

# 每个工作日（周一到周五）凌晨2点执行
0 0 2 ? * MON-FRI

# 每小时执行一次
0 0 * * * ?

# 每30分钟执行一次
0 */30 * * * ?

# 每15分钟执行一次
0 */15 * * * ?
```

---

## 📝 文件命名规则示例

### 占位符说明

- `{datasource}` - 数据源名称
- `{date}` - 日期（格式：yyyyMMdd）
- `{time}` - 时间（格式：HHmmss）
- `{timestamp}` - 时间戳（毫秒）
- `{type}` - 备份类型（full/incremental/differential）

### 命名规则示例

```
# MySQL 全量备份
mysql_full_{datasource}_{date}_{time}.sql.gz

# MySQL 增量备份
mysql_incremental_{datasource}_{date}_{time}.sql.gz

# MongoDB 备份
mongodb_{datasource}_{date}_{time}.archive

# 带时间戳的备份
backup_{datasource}_{timestamp}.sql

# 简单命名
{datasource}_{date}.backup

# 详细命名
{type}_backup_{datasource}_{date}_{time}.sql.gz
```

---

## 🗂️ 文件存储配置示例

### 本地存储

在 **基础设施 → 文件配置** 中配置：

```
存储器：本地磁盘
基础路径：/data/backups
域名：http://localhost:48080
```

### 阿里云 OSS

```
存储器：阿里云 OSS
Endpoint：oss-cn-hangzhou.aliyuncs.com
Bucket：my-backup-bucket
Access Key：LTAI5t...
Secret Key：xxx...
域名：https://my-backup-bucket.oss-cn-hangzhou.aliyuncs.com
```

### MinIO

```
存储器：MinIO
Endpoint：http://192.168.1.100:9000
Bucket：backups
Access Key：minioadmin
Secret Key：minioadmin
域名：http://192.168.1.100:9000
```

---

## 🔐 安全配置建议

### 1. 数据库用户权限

**MySQL 备份用户**：
```sql
CREATE USER 'backup_user'@'%' IDENTIFIED BY 'SecurePassword123!';
GRANT SELECT, LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON *.* TO 'backup_user'@'%';
FLUSH PRIVILEGES;
```

**MongoDB 备份用户**：
```javascript
use admin
db.createUser({
  user: "backup_user",
  pwd: "SecurePassword123!",
  roles: [
    { role: "backup", db: "admin" },
    { role: "restore", db: "admin" }
  ]
})
```

### 2. SSH 密钥配置

生成 SSH 密钥对：
```bash
ssh-keygen -t rsa -b 4096 -C "backup@example.com"
```

将公钥添加到目标服务器：
```bash
ssh-copy-id -i ~/.ssh/id_rsa.pub user@host
```

### 3. 备份文件加密（计划中）

```json
{
  "encryption": {
    "enabled": true,
    "algorithm": "AES-256",
    "password": "EncryptionPassword123!"
  }
}
```

---

## 📊 监控和告警配置（计划中）

### 邮件通知配置

```json
{
  "notification": {
    "email": {
      "enabled": true,
      "recipients": ["admin@example.com", "ops@example.com"],
      "onSuccess": false,
      "onFailure": true
    }
  }
}
```

### 钉钉通知配置

```json
{
  "notification": {
    "dingtalk": {
      "enabled": true,
      "webhook": "https://oapi.dingtalk.com/robot/send?access_token=xxx",
      "secret": "SECxxx",
      "onSuccess": false,
      "onFailure": true
    }
  }
}
```

