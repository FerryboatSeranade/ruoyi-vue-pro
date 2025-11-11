# Ops 模块测试指南

## 📋 概述

本文档提供 yudao-module-ops 模块的测试指南和测试用例。

---

## 🧪 单元测试

### 运行单元测试

```bash
# 运行所有测试
mvn test -pl yudao-module-ops

# 运行指定测试类
mvn test -pl yudao-module-ops -Dtest=OpsDataSourceConfigServiceTest

# 跳过测试
mvn install -pl yudao-module-ops -DskipTests
```

### 测试覆盖率

```bash
# 生成测试覆盖率报告
mvn clean test jacoco:report -pl yudao-module-ops

# 查看报告
open yudao-module-ops/target/site/jacoco/index.html
```

---

## 🔍 功能测试

### 1. 数据源配置测试

#### 测试用例 1.1：创建 MySQL 直连数据源

**前置条件**：
- 已启动后端服务
- 已登录管理后台
- 有可用的 MySQL 数据库

**测试步骤**：
1. 进入 **运维管理 → 数据源配置**
2. 点击 **新增** 按钮
3. 填写以下信息：
   - 数据源名称：`测试MySQL`
   - 数据库类型：`MySQL`
   - 连接方式：`直连`
   - 主机：`localhost`
   - 端口：`3306`
   - 用户名：`root`
   - 密码：`password`
   - 数据库：`test`
4. 点击 **测试连接**
5. 点击 **确定** 保存

**预期结果**：
- 连接测试成功
- 数据源创建成功
- 列表中显示新创建的数据源

#### 测试用例 1.2：创建 MongoDB 数据源

**测试步骤**：
1. 进入 **运维管理 → 数据源配置**
2. 点击 **新增** 按钮
3. 填写以下信息：
   - 数据源名称：`测试MongoDB`
   - 数据库类型：`MongoDB`
   - 连接方式：`直连`
   - 主机：`localhost`
   - 端口：`27017`
   - 用户名：`admin`
   - 密码：`password`
   - 数据库：`admin`
4. 点击 **测试连接**
5. 点击 **确定** 保存

**预期结果**：
- 连接测试成功
- 数据源创建成功

#### 测试用例 1.3：Docker SSH 隧道连接

**前置条件**：
- 有可用的 Docker 容器运行 MySQL
- SSH 服务可访问

**测试步骤**：
1. 进入 **运维管理 → 数据源配置**
2. 点击 **新增** 按钮
3. 填写以下信息：
   - 数据源名称：`Docker MySQL`
   - 数据库类型：`MySQL`
   - 连接方式：`Docker SSH隧道`
   - SSH 主机：`192.168.1.100`
   - SSH 端口：`22`
   - SSH 用户名：`root`
   - SSH 密码：`password`
   - 容器名称：`mysql-container`
   - 数据库端口：`3306`
   - 数据库用户名：`root`
   - 数据库密码：`password`
4. 点击 **测试连接**
5. 点击 **确定** 保存

**预期结果**：
- SSH 连接成功
- 数据库连接成功
- 数据源创建成功

### 2. 备份任务测试

#### 测试用例 2.1：创建全量备份任务

**前置条件**：
- 已创建数据源配置
- 已配置文件存储

**测试步骤**：
1. 进入 **运维管理 → 备份任务**
2. 点击 **新增** 按钮
3. 填写以下信息：
   - 任务名称：`每日全量备份`
   - 数据源：选择已创建的数据源
   - 备份类型：`全量备份`
   - 备份粒度：`实例级别`
   - CRON 表达式：`0 0 2 * * ?`
   - 文件存储配置：选择已配置的存储
   - 文件命名规则：`backup_{datasource}_{date}_{time}`
   - 保留天数：`30`
   - 是否压缩：`是`
4. 点击 **确定** 保存

**预期结果**：
- 备份任务创建成功
- 任务状态为 **运行中**

#### 测试用例 2.2：手动执行备份

**前置条件**：
- 已创建备份任务

**测试步骤**：
1. 进入 **运维管理 → 备份任务**
2. 找到要执行的任务
3. 点击 **执行** 按钮
4. 确认执行

**预期结果**：
- 提示 "备份任务已提交"
- 在备份记录中可以看到新的备份记录
- 备份状态为 **进行中**
- 备份完成后状态变为 **成功**

#### 测试用例 2.3：数据库级别备份

**测试步骤**：
1. 进入 **运维管理 → 备份任务**
2. 点击 **新增** 按钮
3. 填写基本信息
4. 备份粒度选择：`数据库级别`
5. 选择要备份的数据库：`db1`, `db2`
6. 点击 **确定** 保存
7. 点击 **执行** 按钮

**预期结果**：
- 只备份选中的数据库
- 备份文件中只包含 db1 和 db2

#### 测试用例 2.4：表级别备份

**测试步骤**：
1. 进入 **运维管理 → 备份任务**
2. 点击 **新增** 按钮
3. 填写基本信息
4. 备份粒度选择：`表/集合级别`
5. 选择数据库：`db1`
6. 选择表：`table1`, `table2`
7. 点击 **确定** 保存
8. 点击 **执行** 按钮

**预期结果**：
- 只备份选中的表
- 备份文件中只包含 db1.table1 和 db1.table2

### 3. 备份记录测试

#### 测试用例 3.1：查看备份记录

**前置条件**：
- 已执行过备份任务

**测试步骤**：
1. 进入 **运维管理 → 备份记录**
2. 查看备份记录列表

**预期结果**：
- 显示所有备份记录
- 显示备份状态、文件大小、耗时等信息

#### 测试用例 3.2：查看备份详情

**测试步骤**：
1. 进入 **运维管理 → 备份记录**
2. 点击某条记录的 **详情** 按钮

**预期结果**：
- 显示备份详细信息
- 包含备份的数据库、表、文件路径等

#### 测试用例 3.3：删除备份记录

**测试步骤**：
1. 进入 **运维管理 → 备份记录**
2. 选择要删除的记录
3. 点击 **删除** 按钮
4. 确认删除

**预期结果**：
- 备份记录被删除
- 列表中不再显示该记录

---

## 🔄 集成测试

### API 集成测试

使用 Postman 或 curl 测试 API 接口：

```bash
# 1. 登录获取 token
curl -X POST http://localhost:48080/admin-api/system/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. 创建数据源配置
curl -X POST http://localhost:48080/admin-api/ops/datasource-config/create \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试MySQL",
    "dbType": 1,
    "connectionType": 1,
    "config": {
      "host": "localhost",
      "port": 3306,
      "username": "root",
      "password": "password"
    },
    "status": 1
  }'

# 3. 测试连接
curl -X GET "http://localhost:48080/admin-api/ops/datasource-config/test-connection?id=1" \
  -H "Authorization: Bearer {token}"

# 4. 创建备份任务
curl -X POST http://localhost:48080/admin-api/ops/backup-task/create \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试备份任务",
    "datasourceId": 1,
    "backupType": 1,
    "backupGranularity": 1,
    "cronExpression": "0 0 2 * * ?",
    "fileStorageConfigId": 1,
    "fileNameRule": "backup_{date}",
    "retentionDays": 30,
    "compress": true,
    "status": 1
  }'

# 5. 执行备份
curl -X POST "http://localhost:48080/admin-api/ops/backup-task/execute?id=1" \
  -H "Authorization: Bearer {token}"
```

---

## ⚠️ 注意事项

1. **测试环境隔离**：使用独立的测试数据库，避免影响生产数据
2. **清理测试数据**：测试完成后及时清理测试数据
3. **备份文件管理**：测试产生的备份文件需要手动清理
4. **权限测试**：测试不同角色的权限控制
5. **异常场景**：测试网络异常、数据库异常等场景

---

## 📊 测试报告模板

### 测试环境
- 操作系统：Windows 10 / macOS / Linux
- Java 版本：21
- MySQL 版本：8.0
- MongoDB 版本：6.0
- 浏览器：Chrome 120+

### 测试结果
| 测试用例 | 状态 | 备注 |
|---------|------|------|
| 1.1 创建 MySQL 直连数据源 | ✅ 通过 | - |
| 1.2 创建 MongoDB 数据源 | ✅ 通过 | - |
| 1.3 Docker SSH 隧道连接 | ✅ 通过 | - |
| 2.1 创建全量备份任务 | ✅ 通过 | - |
| 2.2 手动执行备份 | ✅ 通过 | - |
| 2.3 数据库级别备份 | ✅ 通过 | - |
| 2.4 表级别备份 | ✅ 通过 | - |
| 3.1 查看备份记录 | ✅ 通过 | - |
| 3.2 查看备份详情 | ✅ 通过 | - |
| 3.3 删除备份记录 | ✅ 通过 | - |

### 问题汇总
- 无

### 测试结论
- 所有功能测试通过
- 系统运行稳定
- 可以发布使用

