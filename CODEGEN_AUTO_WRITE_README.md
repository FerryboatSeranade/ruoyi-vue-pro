# 代码生成自动写入功能 - 快速开始

## 🚀 快速开始

### 1. 执行SQL脚本

```bash
# 在MySQL中执行
mysql -u root -p yudao < sql/mysql/codegen_auto_write.sql
```

### 2. 配置项目路径

登录系统后台 → 【基础设施】→【参数配置】，配置以下参数：

| 配置键 | 配置值示例 | 说明 |
|--------|-----------|------|
| `codegen.project.backend.path` | `D:/projects/ruoyi-vue-pro` | 后端项目根路径 |
| `codegen.project.frontend.path` | `D:/projects/ruoyi-vue-pro/yudao-ui-admin-vue3` | 前端项目根路径 |
| `codegen.auto.write.enabled` | `true` | 启用自动写入 |
| `codegen.backup.enabled` | `true` | 启用备份 |
| `codegen.auto.execute.sql.enabled` | `true` | 启用自动执行SQL |

### 3. 使用功能

1. 进入【基础设施】→【代码生成】
2. 选择一个表，点击【生成代码】
3. 在弹出的对话框中：
   - **方式1**: 选择【下载ZIP包】→ 点击【下载】（原有方式）
   - **方式2**: 选择【直接写入项目】→ 选择冲突策略 → 点击【生成】（新方式）

## 📖 详细文档

- [实现总结](CODEGEN_AUTO_WRITE_IMPLEMENTATION.md) - 查看完整的实现细节
- [测试指南](CODEGEN_AUTO_WRITE_TEST.md) - 查看详细的测试步骤

## 🎯 核心功能

### ✅ 已实现

- [x] 项目路径配置
- [x] 直接写入文件
- [x] 冲突检测
- [x] 备份功能
- [x] 冲突处理对话框
- [x] 自动执行SQL

### ⏸️ 待实现

- [ ] 智能合并
- [ ] 版本控制集成

## 💡 使用建议

### 推荐配置

```
codegen.project.backend.path = D:/projects/ruoyi-vue-pro
codegen.project.frontend.path = D:/projects/ruoyi-vue-pro/yudao-ui-admin-vue3
codegen.auto.write.enabled = true
codegen.backup.enabled = true
codegen.backup.dir = D:/backup/codegen
codegen.auto.execute.sql.enabled = true
```

### 冲突策略选择

| 场景 | 推荐策略 |
|------|---------|
| 首次生成 | 任意（无冲突） |
| 重新生成（未修改过） | 直接覆盖 |
| 重新生成（已修改过） | 备份后覆盖 |
| 只想更新部分文件 | 跳过冲突文件 |

## 🔧 故障排查

### 问题1: 提示"后端项目路径未配置"

**解决方案**: 在【基础设施】→【参数配置】中配置 `codegen.project.backend.path`

### 问题2: 提示"前端项目路径未配置"

**解决方案**: 在【基础设施】→【参数配置】中配置 `codegen.project.frontend.path`

### 问题3: 文件写入失败

**可能原因**:
1. 项目路径配置错误
2. 目录不存在
3. 没有写入权限

**解决方案**:
1. 检查路径配置是否正确
2. 确保目录存在
3. 检查目录权限

### 问题4: SQL执行失败

**可能原因**:
1. SQL语法错误
2. 菜单已存在
3. 权限不足

**解决方案**:
1. 检查生成的SQL是否正确
2. 删除已存在的菜单
3. 检查数据库权限

## 📞 联系方式

如有问题，请提交Issue或联系开发团队。

---

**版本**: 1.0.0  
**更新时间**: 2024年  
**作者**: AI Assistant

