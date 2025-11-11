# Ops 模块 API 文档

## 📖 概述

本文档提供 yudao-module-ops 模块的完整 RESTful API 接口说明。

所有接口的 Base URL：`/admin-api/ops`

---

## 🔐 认证

所有接口都需要在请求头中携带 Token：

```
Authorization: Bearer {token}
```

---

## 📡 数据源配置 API

### 1. 创建数据源配置

**接口**：`POST /datasource-config/create`

**权限**：`ops:datasource-config:create`

**请求体**：
```json
{
  "name": "生产环境MySQL",
  "dbType": 1,
  "connectionType": 1,
  "config": {
    "host": "192.168.1.100",
    "port": 3306,
    "username": "root",
    "password": "password",
    "database": "test"
  },
  "status": 1,
  "remark": "生产环境数据库"
}
```

**响应**：
```json
{
  "code": 0,
  "data": 1,
  "msg": "操作成功"
}
```

### 2. 更新数据源配置

**接口**：`PUT /datasource-config/update`

**权限**：`ops:datasource-config:update`

**请求体**：同创建接口，需额外包含 `id` 字段

### 3. 删除数据源配置

**接口**：`DELETE /datasource-config/delete`

**权限**：`ops:datasource-config:delete`

**参数**：
- `id` (Long): 数据源配置 ID

### 4. 获取数据源配置详情

**接口**：`GET /datasource-config/get`

**权限**：`ops:datasource-config:query`

**参数**：
- `id` (Long): 数据源配置 ID

**响应**：
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "name": "生产环境MySQL",
    "dbType": 1,
    "connectionType": 1,
    "config": {...},
    "status": 1,
    "remark": "生产环境数据库",
    "createTime": "2024-01-01 00:00:00"
  },
  "msg": "操作成功"
}
```

### 5. 分页查询数据源配置

**接口**：`GET /datasource-config/page`

**权限**：`ops:datasource-config:query`

**参数**：
- `pageNo` (Integer): 页码，默认 1
- `pageSize` (Integer): 每页数量，默认 10
- `name` (String): 数据源名称（模糊查询）
- `dbType` (Integer): 数据库类型
- `connectionType` (Integer): 连接方式
- `status` (Integer): 状态
- `createTime` (Array): 创建时间范围

### 6. 测试数据源连接

**接口**：`GET /datasource-config/test-connection`

**权限**：`ops:datasource-config:test`

**参数**：
- `id` (Long): 数据源配置 ID

**响应**：
```json
{
  "code": 0,
  "data": true,
  "msg": "连接成功"
}
```

### 7. 获取数据库列表

**接口**：`GET /datasource-config/get-database-list`

**权限**：`ops:datasource-config:query`

**参数**：
- `id` (Long): 数据源配置 ID

**响应**：
```json
{
  "code": 0,
  "data": ["db1", "db2", "db3"],
  "msg": "操作成功"
}
```

### 8. 获取表列表

**接口**：`GET /datasource-config/get-table-list`

**权限**：`ops:datasource-config:query`

**参数**：
- `id` (Long): 数据源配置 ID
- `database` (String): 数据库名称

**响应**：
```json
{
  "code": 0,
  "data": ["table1", "table2", "table3"],
  "msg": "操作成功"
}
```

---

## 📦 备份任务 API

### 1. 创建备份任务

**接口**：`POST /backup-task/create`

**权限**：`ops:backup-task:create`

**请求体**：
```json
{
  "name": "每日全量备份",
  "datasourceId": 1,
  "backupType": 1,
  "backupGranularity": 2,
  "databases": ["db1", "db2"],
  "tables": {
    "db1": ["table1", "table2"]
  },
  "excludeDatabases": [],
  "excludeTables": {},
  "cronExpression": "0 0 2 * * ?",
  "fileStorageConfigId": 1,
  "fileNameRule": "backup_{datasource}_{date}_{time}",
  "retentionDays": 30,
  "compress": true,
  "status": 1,
  "remark": "每日凌晨2点执行全量备份"
}
```

### 2. 更新备份任务

**接口**：`PUT /backup-task/update`

**权限**：`ops:backup-task:update`

### 3. 删除备份任务

**接口**：`DELETE /backup-task/delete`

**权限**：`ops:backup-task:delete`

### 4. 获取备份任务详情

**接口**：`GET /backup-task/get`

**权限**：`ops:backup-task:query`

### 5. 分页查询备份任务

**接口**：`GET /backup-task/page`

**权限**：`ops:backup-task:query`

### 6. 手动执行备份任务

**接口**：`POST /backup-task/execute`

**权限**：`ops:backup-task:execute`

**参数**：
- `id` (Long): 备份任务 ID

**响应**：
```json
{
  "code": 0,
  "data": 100,
  "msg": "备份任务已提交，记录ID: 100"
}
```

### 7. 启动备份任务

**接口**：`PUT /backup-task/start`

**权限**：`ops:backup-task:start`

### 8. 停止备份任务

**接口**：`PUT /backup-task/stop`

**权限**：`ops:backup-task:stop`

---

## 📝 备份记录 API

### 1. 获取备份记录详情

**接口**：`GET /backup-record/get`

**权限**：`ops:backup-record:query`

### 2. 分页查询备份记录

**接口**：`GET /backup-record/page`

**权限**：`ops:backup-record:query`

### 3. 按任务查询备份记录

**接口**：`GET /backup-record/list-by-task`

**权限**：`ops:backup-record:query`

**参数**：
- `taskId` (Long): 备份任务 ID

### 4. 删除备份记录

**接口**：`DELETE /backup-record/delete`

**权限**：`ops:backup-record:delete`

---

## 📊 数据字典

### 数据库类型 (ops_database_type)

| 值 | 标签 | 说明 |
|----|------|------|
| 1 | MySQL | MySQL 数据库 |
| 2 | MongoDB | MongoDB 数据库 |
| 3 | PostgreSQL | PostgreSQL 数据库 |
| 4 | Redis | Redis 数据库 |
| 5 | Oracle | Oracle 数据库 |

### 连接方式 (ops_connection_type)

| 值 | 标签 | 说明 |
|----|------|------|
| 1 | 直连 | 直接连接数据库 |
| 2 | Docker SSH隧道 | 通过 SSH 隧道连接 Docker 容器 |

### 备份类型 (ops_backup_type)

| 值 | 标签 | 说明 |
|----|------|------|
| 1 | 全量备份 | 备份所有数据 |
| 2 | 增量备份 | 仅备份变更数据 |
| 3 | 差异备份 | 备份与上次全量备份的差异 |

### 备份粒度 (ops_backup_granularity)

| 值 | 标签 | 说明 |
|----|------|------|
| 1 | 实例级别 | 备份整个数据库实例 |
| 2 | 数据库级别 | 备份指定数据库 |
| 3 | 表/集合级别 | 备份指定表或集合 |

### 备份状态 (ops_backup_status)

| 值 | 标签 | 说明 |
|----|------|------|
| 1 | 进行中 | 备份正在执行 |
| 2 | 成功 | 备份成功完成 |
| 3 | 失败 | 备份执行失败 |

