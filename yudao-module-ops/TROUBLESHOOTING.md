# Ops 模块常见问题排查

## 🎯 最新修复（2025-11-09）

### ✅ 修复：数据源配置创建时的 Jackson 类型转换错误

**错误信息 1**：
```
cn.hutool.core.convert.ConvertException: Can not Converter from [java.util.LinkedHashMap] to [cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig]
```

**错误信息 2**：
```
com.fasterxml.jackson.databind.exc.InvalidTypeIdException: Could not resolve subtype of [simple type, class cn.iocoder.yudao.module.ops.framework.database.core.client.mysql.MySQLClientConfig]: missing type id property '@class'
```

**根本原因**：

1. **第一个错误**：前端发送的 `config` 字段是 `Map<String, Object>` 类型，后端 DO 中的 `config` 是 `DatabaseClientConfig` 接口类型，`BeanUtils.toBean` 无法直接转换

2. **第二个错误**：`DatabaseClientConfig` 接口使用了 `@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)` 注解，Jackson 在反序列化时要求 JSON 中必须包含 `@class` 字段来标识具体的实现类，但前端发送的 JSON 中没有这个字段

**修复方案**：

1. **修改 `createDataSourceConfig` 和 `updateDataSourceConfig` 方法**：
   - 不再使用 `BeanUtils.toBean` 进行整体转换
   - 改为手动设置每个字段，排除 `config` 字段
   - 单独调用 `parseClientConfig` 方法将 Map 转换为具体的 Config 对象

2. **修改 `parseClientConfig` 方法**：
   - 使用 `ObjectMapper.convertValue()` 方法直接将 Map 转换为具体的 Config 类
   - `convertValue()` 方法不会触发 `@JsonTypeInfo` 的类型检查，因为我们已经明确指定了目标类型
   - 添加异常处理和日志记录

3. **添加新的错误码**：
   - `DATASOURCE_CONFIG_INVALID`：数据源配置格式不正确

**核心代码**：

```java
// 手动设置字段，排除 config
OpsDataSourceConfigDO dataSourceConfig = new OpsDataSourceConfigDO();
dataSourceConfig.setName(createReqVO.getName());
dataSourceConfig.setDbType(createReqVO.getDbType());
dataSourceConfig.setConnectionType(createReqVO.getConnectionType());
dataSourceConfig.setStatus(createReqVO.getStatus());
dataSourceConfig.setRemark(createReqVO.getRemark());
// 单独转换 config
dataSourceConfig.setConfig(parseClientConfig(createReqVO.getDbType(), createReqVO.getConfig()));

// parseClientConfig 方法
private DatabaseClientConfig parseClientConfig(Integer dbType, Map<String, Object> config) {
    DatabaseTypeEnum databaseType = DatabaseTypeEnum.getByType(dbType);
    if (databaseType == null) {
        throw exception(DATASOURCE_CONFIG_DB_TYPE_NOT_SUPPORTED);
    }
    try {
        ObjectMapper mapper = new ObjectMapper();
        // 使用 convertValue 直接转换，不触发 @JsonTypeInfo 检查
        return mapper.convertValue(config, databaseType.getConfigClass());
    } catch (Exception e) {
        log.error("[parseClientConfig][转换配置失败，dbType={}, config={}]", dbType, config, e);
        throw exception(DATASOURCE_CONFIG_INVALID);
    }
}
```

**修改的文件**：
- `yudao-module-ops/src/main/java/cn/iocoder/yudao/module/ops/service/datasource/OpsDataSourceConfigServiceImpl.java`
- `yudao-module-ops/src/main/java/cn/iocoder/yudao/module/ops/enums/ErrorCodeConstants.java`

**测试**：
现在可以正常创建数据源配置，发送以下请求：
```bash
curl 'http://localhost:48080/admin-api/ops/datasource-config/create' \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer YOUR_TOKEN' \
  --data-raw '{"name":"mysql","dbType":1,"connectionType":1,"config":{"host":"localhost","port":3306,"username":"root","password":"123456"},"remark":"","status":0}'
```

---

## 🔧 前端问题

### 问题 1：访问 /ops/backup/task 或 /ops/backup/record 显示页面不存在

**原因**：前端代码修改后需要重新编译才能生效。

**解决方案**：

1. **停止前端服务**（如果正在运行）
   - 在终端按 `Ctrl + C` 停止

2. **重新启动前端服务**
   ```bash
   cd yudao-ui-admin-vue3
   npm run dev
   ```

3. **清除浏览器缓存**
   - 按 `Ctrl + Shift + Delete` 清除缓存
   - 或者使用无痕模式访问

4. **强制刷新页面**
   - 按 `Ctrl + F5` 强制刷新

5. **检查路由配置**
   - 确认 `src/router/modules/remaining.ts` 中已包含 ops 路由配置
   - 确认路由路径正确：`/ops/backup/task` 和 `/ops/backup/record`

---

### 问题 2：数据库类型和连接方式下拉列表只显示数字

**原因**：字典数据未正确加载或字典类型未定义。

**解决方案**：

#### 步骤 1：确认字典类型已定义

检查 `yudao-ui-admin-vue3/src/utils/dict.ts` 文件，确保包含以下内容：

```typescript
// ========== OPS - 运维管理模块  ==========
OPS_DATABASE_TYPE = 'ops_database_type', // 数据库类型
OPS_CONNECTION_TYPE = 'ops_connection_type', // 连接方式
OPS_BACKUP_TYPE = 'ops_backup_type', // 备份类型
OPS_BACKUP_GRANULARITY = 'ops_backup_granularity', // 备份粒度
OPS_BACKUP_STATUS = 'ops_backup_status' // 备份状态
```

✅ **已修复**：字典类型已添加到 `dict.ts` 文件中。

#### 步骤 2：确认字典数据已导入数据库

执行以下 SQL 脚本：

```bash
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_dict_data.sql
```

或者在数据库管理工具中执行 `ops_dict_data.sql` 文件。

#### 步骤 3：验证字典数据

在数据库中执行以下查询：

```sql
SELECT * FROM system_dict_data WHERE dict_type LIKE 'ops_%';
```

应该返回以下字典类型的数据：
- `ops_database_type`
- `ops_connection_type`
- `ops_backup_type`
- `ops_backup_granularity`
- `ops_backup_status`

#### 步骤 4：重启后端服务

字典数据是在后端启动时加载的，修改字典数据后需要重启后端：

```bash
# 停止后端服务（Ctrl + C）
# 重新启动
cd yudao-server
mvn spring-boot:run
```

#### 步骤 5：重启前端服务

```bash
cd yudao-ui-admin-vue3
# 停止前端服务（Ctrl + C）
npm run dev
```

#### 步骤 6：清除浏览器缓存并刷新

- 按 `Ctrl + Shift + Delete` 清除缓存
- 按 `Ctrl + F5` 强制刷新页面

---

### 问题 3：下拉列表默认显示数字 1

**原因**：表单初始化时给 `dbType` 和 `connectionType` 设置了默认值 `1`。

**解决方案**：

✅ **已修复**：已将默认值从 `1` 改为 `undefined`，现在下拉列表会显示占位符文本。

修改位置：`yudao-ui-admin-vue3/src/views/ops/datasource/DataSourceConfigForm.vue`

```typescript
// 修改前
const formData = ref<DataSourceConfigVO>({
  dbType: 1,
  connectionType: 1,
  // ...
})

// 修改后
const formData = ref<DataSourceConfigVO>({
  dbType: undefined,
  connectionType: undefined,
  // ...
})
```

---

## 🔧 后端问题

### 问题 4：启动时报 Bean 命名冲突

**错误信息**：
```
ConflictingBeanDefinitionException: Annotation-specified bean name 'dataSourceConfigMapper' conflicts with existing bean
```

**解决方案**：

✅ **已修复**：所有 Bean 已重命名，添加 `Ops` 前缀：
- `DataSourceConfigController` → `OpsDataSourceConfigController`
- `DataSourceConfigService` → `OpsDataSourceConfigService`
- `DataSourceConfigServiceImpl` → `OpsDataSourceConfigServiceImpl`
- `DataSourceConfigMapper` → `OpsDataSourceConfigMapper`
- `DataSourceConfigDO` → `OpsDataSourceConfigDO`

---

### 问题 5：枚举类编译错误

**错误信息**：
```
Enum types cannot have constructors with parameters
```

**解决方案**：

✅ **已修复**：已移除枚举类上的 `@AllArgsConstructor` 注解，手动定义构造器。

---

## 🗄️ 数据库问题

### 问题 6：菜单不显示

**原因**：菜单数据未导入数据库。

**解决方案**：

执行菜单配置脚本：

```bash
mysql -u root -p your_database < yudao-module-ops/sql/mysql/ops_menu.sql
```

---

### 问题 7：字典数据插入失败

**错误信息**：
```
Unknown column 'value_type' in 'field list'
```

**解决方案**：

✅ **已修复**：已从 INSERT 语句中移除 `value_type` 字段。

使用修复后的 `ops_dict_data.sql` 文件重新执行。

---

## 🔍 调试技巧

### 1. 检查前端控制台

打开浏览器开发者工具（F12），查看 Console 标签页：
- 检查是否有 JavaScript 错误
- 检查 API 请求是否成功
- 检查字典数据是否正确加载

### 2. 检查网络请求

在开发者工具的 Network 标签页：
- 检查 API 请求的状态码
- 检查请求和响应的数据格式
- 检查是否有 404 或 500 错误

### 3. 检查后端日志

查看后端控制台输出：
- 检查是否有异常堆栈
- 检查 SQL 执行日志
- 检查 Bean 加载日志

### 4. 检查数据库

使用数据库管理工具：
- 检查表是否创建成功
- 检查字典数据是否插入成功
- 检查菜单数据是否插入成功

---

## 📞 获取帮助

如果以上方法都无法解决问题，请：

1. 查看完整的错误日志
2. 检查 `QUICK_START.md` 和 `DEPLOYMENT.md`
3. 在 GitHub 上提交 Issue，附上：
   - 错误信息
   - 操作步骤
   - 环境信息（Java 版本、MySQL 版本等）

---

## ✅ 快速检查清单

部署完成后，请按以下清单检查：

- [ ] 后端服务启动成功，无错误日志
- [ ] 前端服务启动成功，无编译错误
- [ ] 数据库表已创建（ops_datasource_config、ops_backup_task、ops_backup_record）
- [ ] 字典数据已导入（执行 ops_dict_data.sql）
- [ ] 菜单数据已导入（执行 ops_menu.sql）
- [ ] 可以访问 http://localhost/ops/datasource
- [ ] 可以访问 http://localhost/ops/backup/task
- [ ] 可以访问 http://localhost/ops/backup/record
- [ ] 数据库类型下拉列表显示正确（MySQL、MongoDB 等）
- [ ] 连接方式下拉列表显示正确（直连、Docker SSH隧道）
- [ ] 新增数据源时，下拉列表显示占位符，不是默认值

