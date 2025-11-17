package cn.iocoder.yudao.module.infra.service.codegen.inner;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.column.CodegenSyncColumnToDBRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenTableDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.dal.mysql.codegen.CodegenColumnMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.codegen.CodegenTableMapper;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import cn.iocoder.yudao.module.infra.service.db.DataSourceConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 代码生成字段同步到数据库管理器
 *
 * @author 芋道源码
 */
@Component
@Slf4j
public class CodegenColumnSyncManager {

    private static final String CONFIG_KEY_SYNC_ENABLED = "codegen.sync.column.to.db.enabled";

    @Resource
    private ConfigService configService;

    @Resource
    private CodegenTableMapper codegenTableMapper;

    @Resource
    private CodegenColumnMapper codegenColumnMapper;

    @Resource
    private DataSourceConfigService dataSourceConfigService;

    /**
     * 同步字段到数据库
     *
     * @param tableId 表ID
     * @return 同步结果
     */
    public CodegenSyncColumnToDBRespVO syncColumnsToDatabase(Long tableId) {
        log.info("[syncColumnsToDatabase][========== 字段同步到数据库开始 ==========]");
        log.info("[syncColumnsToDatabase][表ID: {}]", tableId);

        // 1. 检查配置
        ConfigDO config = configService.getConfigByKey(CONFIG_KEY_SYNC_ENABLED);
        String enabled = config != null ? config.getValue() : null;
        log.info("[syncColumnsToDatabase][配置项 {} = {}]", CONFIG_KEY_SYNC_ENABLED, enabled);

        if (!"true".equalsIgnoreCase(enabled)) {
            log.warn("[syncColumnsToDatabase][⚠️ 字段同步到数据库功能未启用，跳过执行]");
            log.info("[syncColumnsToDatabase][提示：请在【基础设施】→【参数配置】中设置 {} = true]", CONFIG_KEY_SYNC_ENABLED);
            log.info("[syncColumnsToDatabase][========== 字段同步到数据库结束 ==========]");
            return CodegenSyncColumnToDBRespVO.builder()
                    .successCount(0)
                    .failCount(0)
                    .successSqls(new ArrayList<>())
                    .failSqls(new ArrayList<>())
                    .build();
        }

        log.info("[syncColumnsToDatabase][✅ 功能已启用]");

        // 2. 获取表信息
        CodegenTableDO table = codegenTableMapper.selectById(tableId);
        if (table == null) {
            log.error("[syncColumnsToDatabase][❌ 表不存在: {}]", tableId);
            return buildErrorResult("表不存在");
        }

        log.info("[syncColumnsToDatabase][表名: {}]", table.getTableName());

        // 3. 获取字段列表
        List<CodegenColumnDO> columns = codegenColumnMapper.selectListByTableId(tableId);
        log.info("[syncColumnsToDatabase][字段数量: {}]", columns.size());

        // 4. 生成ALTER TABLE SQL
        List<String> sqls = generateAlterTableSqls(table, columns);
        log.info("[syncColumnsToDatabase][生成 {} 条ALTER TABLE语句]", sqls.size());

        if (sqls.isEmpty()) {
            log.info("[syncColumnsToDatabase][没有需要同步的字段变更]");
            log.info("[syncColumnsToDatabase][========== 字段同步到数据库结束 ==========]");
            return CodegenSyncColumnToDBRespVO.builder()
                    .successCount(0)
                    .failCount(0)
                    .successSqls(new ArrayList<>())
                    .failSqls(new ArrayList<>())
                    .build();
        }

        // 5. 执行SQL
        List<String> successSqls = new ArrayList<>();
        List<CodegenSyncColumnToDBRespVO.FailSql> failSqls = new ArrayList<>();

        JdbcTemplate jdbcTemplate = createJdbcTemplate(table.getDataSourceConfigId());
        if (jdbcTemplate == null) {
            log.error("[syncColumnsToDatabase][❌ 无法创建数据库连接]");
            return buildErrorResult("无法创建数据库连接");
        }

        int index = 0;
        for (String sql : sqls) {
            index++;
            log.info("[syncColumnsToDatabase][准备执行第 {}/{} 条SQL]", index, sqls.size());
            log.info("[syncColumnsToDatabase][SQL: {}]", sql);

            try {
                jdbcTemplate.execute(sql);
                successSqls.add(sql);
                log.info("[syncColumnsToDatabase][✅ 第 {}/{} 条SQL执行成功]", index, sqls.size());
            } catch (Exception e) {
                log.error("[syncColumnsToDatabase][❌ 第 {}/{} 条SQL执行失败]", index, sqls.size());
                log.error("[syncColumnsToDatabase][失败原因: {}]", e.getMessage());
                failSqls.add(CodegenSyncColumnToDBRespVO.FailSql.builder()
                        .sql(sql)
                        .reason(e.getMessage())
                        .build());
            }
        }

        log.info("[syncColumnsToDatabase][========== 执行结果汇总 ==========]");
        log.info("[syncColumnsToDatabase][成功执行: {} 条]", successSqls.size());
        log.info("[syncColumnsToDatabase][执行失败: {} 条]", failSqls.size());
        log.info("[syncColumnsToDatabase][========== 字段同步到数据库结束 ==========]");

        return CodegenSyncColumnToDBRespVO.builder()
                .successCount(successSqls.size())
                .failCount(failSqls.size())
                .successSqls(successSqls)
                .failSqls(failSqls)
                .build();
    }

    /**
     * 生成ALTER TABLE SQL语句
     */
    private List<String> generateAlterTableSqls(CodegenTableDO table, List<CodegenColumnDO> columns) {
        List<String> sqls = new ArrayList<>();

        // 获取数据库中已存在的字段信息（包含完整的字段定义）
        Map<String, DatabaseColumnInfo> existingColumns = getExistingColumnsInfo(table);

        log.info("[generateAlterTableSqls][开始生成SQL，共 {} 个字段需要处理]", columns.size());

        for (CodegenColumnDO column : columns) {
            String sql;
            DatabaseColumnInfo dbColumnInfo = existingColumns.get(column.getColumnName().toLowerCase());

            if (dbColumnInfo != null) {
                // 字段已存在，使用 MODIFY COLUMN
                log.info("[generateAlterTableSqls][字段 {} 已存在于数据库，生成 MODIFY COLUMN]", column.getColumnName());
                sql = buildModifyColumnSql(table.getTableName(), column, dbColumnInfo);
            } else {
                // 字段不存在，使用 ADD COLUMN
                log.info("[generateAlterTableSqls][字段 {} 不存在于数据库，生成 ADD COLUMN]", column.getColumnName());
                sql = buildAddColumnSql(table.getTableName(), column);
            }

            if (StrUtil.isNotBlank(sql)) {
                sqls.add(sql);
                log.debug("[generateAlterTableSqls][生成SQL: {}]", sql);
            } else {
                log.warn("[generateAlterTableSqls][字段 {} 生成的SQL为空，跳过]", column.getColumnName());
            }
        }

        log.info("[generateAlterTableSqls][SQL生成完成，共生成 {} 条SQL]", sqls.size());
        return sqls;
    }

    /**
     * 填充字段的数据库属性（AUTO_INCREMENT、DEFAULT、UNIQUE等）
     *
     * @param columns 字段列表
     * @param table 表信息
     */
    public void fillColumnAttributes(List<CodegenColumnDO> columns, CodegenTableDO table) {
        if (CollUtil.isEmpty(columns) || table == null) {
            return;
        }

        try {
            // 获取数据库中的字段信息
            Map<String, DatabaseColumnInfo> dbColumnsInfo = getExistingColumnsInfo(table);

            // 填充每个字段的属性
            for (CodegenColumnDO column : columns) {
                DatabaseColumnInfo dbInfo = dbColumnsInfo.get(column.getColumnName().toLowerCase());
                if (dbInfo != null) {
                    // 是否自增
                    column.setAutoIncrement(dbInfo.extra != null &&
                        dbInfo.extra.toLowerCase().contains("auto_increment"));

                    // 默认值
                    column.setDefaultValue(dbInfo.columnDefault);

                    // 是否唯一
                    column.setUniqueKey("UNI".equals(dbInfo.columnKey));

                    // 额外属性
                    column.setExtra(dbInfo.extra);

                    log.debug("[fillColumnAttributes][字段 {} 属性: autoIncrement={}, defaultValue={}, uniqueKey={}, extra={}]",
                        column.getColumnName(), column.getAutoIncrement(), column.getDefaultValue(),
                        column.getUniqueKey(), column.getExtra());
                }
            }

            log.info("[fillColumnAttributes][成功填充 {} 个字段的数据库属性]", columns.size());
        } catch (Exception e) {
            log.error("[fillColumnAttributes][填充字段属性失败]", e);
        }
    }

    /**
     * 获取数据库中已存在的字段信息（包含完整定义）
     */
    private Map<String, DatabaseColumnInfo> getExistingColumnsInfo(CodegenTableDO table) {
        Map<String, DatabaseColumnInfo> existingColumns = new HashMap<>();
        try {
            JdbcTemplate jdbcTemplate = createJdbcTemplate(table.getDataSourceConfigId());
            if (jdbcTemplate == null) {
                return existingColumns;
            }

            // 查询字段的完整信息，包括所有重要属性
            String sql = "SELECT " +
                         "COLUMN_NAME, COLUMN_TYPE, DATA_TYPE, " +
                         "CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION, NUMERIC_SCALE, " +
                         "IS_NULLABLE, COLUMN_DEFAULT, EXTRA, COLUMN_KEY, COLUMN_COMMENT " +
                         "FROM INFORMATION_SCHEMA.COLUMNS " +
                         "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?";

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, table.getTableName());

            for (Map<String, Object> row : rows) {
                String columnName = (String) row.get("COLUMN_NAME");
                String columnType = (String) row.get("COLUMN_TYPE");  // 如: varchar(255), int(11), decimal(10,2)
                String dataType = (String) row.get("DATA_TYPE");      // 如: varchar, int, decimal

                // 安全地获取数值类型字段（可能是 Long 或 Integer）
                Long charMaxLength = getLongValue(row.get("CHARACTER_MAXIMUM_LENGTH"));
                Long numericPrecision = getLongValue(row.get("NUMERIC_PRECISION"));
                Long numericScale = getLongValue(row.get("NUMERIC_SCALE"));

                // 获取重要的字段属性
                String isNullable = (String) row.get("IS_NULLABLE");
                String columnDefault = (String) row.get("COLUMN_DEFAULT");
                String extra = (String) row.get("EXTRA");
                String columnKey = (String) row.get("COLUMN_KEY");
                String columnComment = (String) row.get("COLUMN_COMMENT");

                DatabaseColumnInfo info = new DatabaseColumnInfo();
                info.columnName = columnName;
                info.columnType = columnType;
                info.dataType = dataType;
                info.charMaxLength = charMaxLength;
                info.numericPrecision = numericPrecision;
                info.numericScale = numericScale;
                info.isNullable = isNullable;
                info.columnDefault = columnDefault;
                info.extra = extra;
                info.columnKey = columnKey;
                info.columnComment = columnComment;

                existingColumns.put(columnName.toLowerCase(), info);
            }

            log.info("[getExistingColumnsInfo][表 {} 已存在 {} 个字段]", table.getTableName(), existingColumns.size());
        } catch (Exception e) {
            log.error("[getExistingColumnsInfo][查询已存在字段信息失败]", e);
        }
        return existingColumns;
    }

    /**
     * 安全地将 Object 转换为 Long
     * 处理数据库返回的可能是 Long 或 Integer 的情况
     */
    private Long getLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }

    /**
     * 数据库字段信息
     */
    private static class DatabaseColumnInfo {
        String columnName;      // 字段名
        String columnType;      // 完整类型，如: varchar(255), int(11), decimal(10,2)
        String dataType;        // 基础类型，如: varchar, int, decimal
        Long charMaxLength;     // 字符最大长度（varchar, char）
        Long numericPrecision;  // 数字精度（int, decimal）
        Long numericScale;      // 数字小数位数（decimal）

        // 新增：重要的字段属性
        String isNullable;      // 是否允许为空：YES/NO
        String columnDefault;   // 默认值
        String extra;           // 额外属性：auto_increment, on update current_timestamp
        String columnKey;       // 键类型：PRI(主键), UNI(唯一), MUL(索引)
        String columnComment;   // 字段注释
    }

    /**
     * 构建ADD COLUMN SQL
     */
    private String buildAddColumnSql(String tableName, CodegenColumnDO column) {
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE `").append(tableName).append("` ");
        sql.append("ADD COLUMN `").append(column.getColumnName()).append("` ");

        // 数据类型和长度（新字段没有数据库信息，传null）
        sql.append(buildColumnType(column, null));

        // 是否允许为空
        if (column.getNullable() != null && !column.getNullable()) {
            sql.append(" NOT NULL");
        }

        // 默认值（用户设置的）
        if (StrUtil.isNotBlank(column.getDefaultValue())) {
            String defaultValue = column.getDefaultValue();
            if ("CURRENT_TIMESTAMP".equalsIgnoreCase(defaultValue) || defaultValue.contains("CURRENT_TIMESTAMP")) {
                sql.append(" DEFAULT CURRENT_TIMESTAMP");
            } else if (defaultValue.startsWith("'") && defaultValue.endsWith("'")) {
                // 字符串默认值，已经有引号
                sql.append(" DEFAULT ").append(defaultValue);
            } else if (isNumeric(defaultValue)) {
                // 数字默认值
                sql.append(" DEFAULT ").append(defaultValue);
            } else {
                // 其他情况，加引号
                sql.append(" DEFAULT '").append(defaultValue).append("'");
            }
            log.debug("[buildAddColumnSql][字段 {} 设置默认值: {}]", column.getColumnName(), defaultValue);
        }

        // AUTO_INCREMENT（用户设置的）
        if (column.getAutoIncrement() != null && column.getAutoIncrement()) {
            sql.append(" AUTO_INCREMENT");
            log.debug("[buildAddColumnSql][字段 {} 设置 AUTO_INCREMENT]", column.getColumnName());
        }

        // ON UPDATE CURRENT_TIMESTAMP（从 extra 字段读取）
        if (StrUtil.isNotBlank(column.getExtra()) && column.getExtra().toLowerCase().contains("on update")) {
            sql.append(" ON UPDATE CURRENT_TIMESTAMP");
            log.debug("[buildAddColumnSql][字段 {} 设置 ON UPDATE CURRENT_TIMESTAMP]", column.getColumnName());
        }

        // 注释
        if (StrUtil.isNotBlank(column.getColumnComment())) {
            sql.append(" COMMENT '").append(column.getColumnComment()).append("'");
        }

        return sql.toString();
    }

    /**
     * 构建MODIFY COLUMN SQL
     *
     * @param tableName 表名
     * @param column 字段配置
     * @param dbColumnInfo 数据库中的字段信息（用于获取实际长度）
     */
    private String buildModifyColumnSql(String tableName, CodegenColumnDO column, DatabaseColumnInfo dbColumnInfo) {
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE `").append(tableName).append("` ");
        sql.append("MODIFY COLUMN `").append(column.getColumnName()).append("` ");

        // 数据类型和长度
        sql.append(buildColumnType(column, dbColumnInfo));

        // 是否允许为空（优先使用用户设置，否则使用数据库中的值）
        if (column.getNullable() != null) {
            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }
        } else if (dbColumnInfo != null && "NO".equals(dbColumnInfo.isNullable)) {
            sql.append(" NOT NULL");
        }

        // 默认值（优先使用用户设置，否则从数据库中保留）
        String defaultValue = null;
        if (StrUtil.isNotBlank(column.getDefaultValue())) {
            // 用户设置了默认值
            defaultValue = column.getDefaultValue();
            log.debug("[buildModifyColumnSql][字段 {} 使用用户设置的默认值: {}]", column.getColumnName(), defaultValue);
        } else if (dbColumnInfo != null && StrUtil.isNotBlank(dbColumnInfo.columnDefault)) {
            // 从数据库保留默认值
            defaultValue = dbColumnInfo.columnDefault;
            log.debug("[buildModifyColumnSql][字段 {} 保留数据库的默认值: {}]", column.getColumnName(), defaultValue);
        }

        if (StrUtil.isNotBlank(defaultValue)) {
            if ("CURRENT_TIMESTAMP".equalsIgnoreCase(defaultValue) || defaultValue.contains("CURRENT_TIMESTAMP")) {
                sql.append(" DEFAULT CURRENT_TIMESTAMP");
            } else if (defaultValue.startsWith("'") && defaultValue.endsWith("'")) {
                // 字符串默认值，已经有引号
                sql.append(" DEFAULT ").append(defaultValue);
            } else if (isNumeric(defaultValue)) {
                // 数字默认值
                sql.append(" DEFAULT ").append(defaultValue);
            } else {
                // 其他情况，加引号
                sql.append(" DEFAULT '").append(defaultValue).append("'");
            }
        }

        // AUTO_INCREMENT（优先使用用户设置，否则从数据库中保留）
        boolean hasAutoIncrement = false;
        if (column.getAutoIncrement() != null) {
            // 用户明确设置了是否自增
            hasAutoIncrement = column.getAutoIncrement();
            log.debug("[buildModifyColumnSql][字段 {} 使用用户设置的自增属性: {}]", column.getColumnName(), hasAutoIncrement);
        } else if (dbColumnInfo != null && dbColumnInfo.extra != null &&
                   dbColumnInfo.extra.toLowerCase().contains("auto_increment")) {
            // 从数据库保留自增属性
            hasAutoIncrement = true;
            log.debug("[buildModifyColumnSql][字段 {} 保留数据库的 AUTO_INCREMENT 属性]", column.getColumnName());
        }
        if (hasAutoIncrement) {
            sql.append(" AUTO_INCREMENT");
        }

        // ON UPDATE CURRENT_TIMESTAMP（优先使用用户设置，否则从数据库中保留）
        boolean hasOnUpdate = false;
        if (StrUtil.isNotBlank(column.getExtra()) && column.getExtra().toLowerCase().contains("on update")) {
            // 用户设置了 ON UPDATE
            hasOnUpdate = true;
            log.debug("[buildModifyColumnSql][字段 {} 使用用户设置的 ON UPDATE]", column.getColumnName());
        } else if (dbColumnInfo != null && dbColumnInfo.extra != null &&
                   dbColumnInfo.extra.toLowerCase().contains("on update")) {
            // 从数据库保留 ON UPDATE
            hasOnUpdate = true;
            log.debug("[buildModifyColumnSql][字段 {} 保留数据库的 ON UPDATE CURRENT_TIMESTAMP]", column.getColumnName());
        }
        if (hasOnUpdate) {
            sql.append(" ON UPDATE CURRENT_TIMESTAMP");
        }

        // 注释（优先使用用户设置，否则使用数据库中的值）
        if (StrUtil.isNotBlank(column.getColumnComment())) {
            sql.append(" COMMENT '").append(column.getColumnComment()).append("'");
        } else if (dbColumnInfo != null && StrUtil.isNotBlank(dbColumnInfo.columnComment)) {
            sql.append(" COMMENT '").append(dbColumnInfo.columnComment).append("'");
        }

        return sql.toString();
    }

    /**
     * 判断字符串是否为数字
     */
    private boolean isNumeric(String str) {
        if (StrUtil.isBlank(str)) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 构建字段类型（包含长度）
     * 优先级：
     * 1. 用户在界面上设置的 columnLength
     * 2. 数据库中已存在的字段长度（从 dbColumnInfo 获取）
     * 3. 默认长度（最后的兜底方案）
     *
     * @param column 字段配置
     * @param dbColumnInfo 数据库中的字段信息（可能为null，表示新字段）
     */
    private String buildColumnType(CodegenColumnDO column, DatabaseColumnInfo dbColumnInfo) {
        StringBuilder type = new StringBuilder();
        String dataType = column.getDataType().toUpperCase();
        type.append(dataType);

        // 需要长度的数据类型
        Set<String> typesNeedLength = Set.of("VARCHAR", "CHAR", "DECIMAL", "INT", "BIGINT", "TINYINT", "SMALLINT", "MEDIUMINT");

        if (typesNeedLength.contains(dataType)) {
            String length = determineColumnLength(column, dbColumnInfo);

            if (StrUtil.isNotBlank(length)) {
                type.append("(").append(length).append(")");
            }
        }

        return type.toString();
    }

    /**
     * 确定字段长度
     * 优先级：用户设置 > 数据库实际值 > 默认值
     */
    private String determineColumnLength(CodegenColumnDO column, DatabaseColumnInfo dbColumnInfo) {
        // 1. 优先使用用户在界面上设置的长度
        if (StrUtil.isNotBlank(column.getColumnLength())) {
            log.debug("[determineColumnLength][字段 {} 使用用户设置的长度: {}]", column.getColumnName(), column.getColumnLength());
            return column.getColumnLength();
        }

        // 2. 如果用户没有设置，尝试从数据库中获取实际长度
        if (dbColumnInfo != null) {
            String dbLength = extractLengthFromDatabase(column.getDataType(), dbColumnInfo);
            if (StrUtil.isNotBlank(dbLength)) {
                log.info("[determineColumnLength][字段 {} 使用数据库中的实际长度: {}]", column.getColumnName(), dbLength);
                return dbLength;
            }
        }

        // 3. 最后使用默认长度（仅作为兜底）
        String defaultLength = getDefaultLength(column.getDataType().toUpperCase());
        if (StrUtil.isNotBlank(defaultLength)) {
            log.warn("[determineColumnLength][字段 {} 无法从数据库获取长度，使用默认长度: {}]", column.getColumnName(), defaultLength);
        }
        return defaultLength;
    }

    /**
     * 从数据库字段信息中提取长度
     */
    private String extractLengthFromDatabase(String dataType, DatabaseColumnInfo dbInfo) {
        String upperDataType = dataType.toUpperCase();

        // VARCHAR, CHAR 类型：使用 CHARACTER_MAXIMUM_LENGTH
        if ("VARCHAR".equals(upperDataType) || "CHAR".equals(upperDataType)) {
            if (dbInfo.charMaxLength != null) {
                return String.valueOf(dbInfo.charMaxLength);
            }
        }

        // DECIMAL 类型：使用 NUMERIC_PRECISION 和 NUMERIC_SCALE
        if ("DECIMAL".equals(upperDataType)) {
            if (dbInfo.numericPrecision != null) {
                if (dbInfo.numericScale != null && dbInfo.numericScale > 0) {
                    return dbInfo.numericPrecision + "," + dbInfo.numericScale;
                } else {
                    return String.valueOf(dbInfo.numericPrecision);
                }
            }
        }

        // INT, BIGINT, TINYINT 等整数类型：使用 NUMERIC_PRECISION
        if ("INT".equals(upperDataType) || "BIGINT".equals(upperDataType) ||
            "TINYINT".equals(upperDataType) || "SMALLINT".equals(upperDataType) ||
            "MEDIUMINT".equals(upperDataType)) {
            if (dbInfo.numericPrecision != null) {
                return String.valueOf(dbInfo.numericPrecision);
            }
        }

        return null;
    }

    /**
     * 获取数据类型的默认长度（仅作为兜底方案）
     */
    private String getDefaultLength(String dataType) {
        return switch (dataType) {
            case "VARCHAR" -> "255";
            case "CHAR" -> "50";
            case "INT" -> "11";
            case "BIGINT" -> "20";
            case "TINYINT" -> "4";
            case "SMALLINT" -> "6";
            case "MEDIUMINT" -> "9";
            case "DECIMAL" -> "10,2";
            default -> null;
        };
    }

    /**
     * 创建JdbcTemplate
     */
    private JdbcTemplate createJdbcTemplate(Long dataSourceConfigId) {
        try {
            var dataSourceConfig = dataSourceConfigService.getDataSourceConfig(dataSourceConfigId);
            if (dataSourceConfig == null) {
                log.error("[createJdbcTemplate][数据源配置不存在: {}]", dataSourceConfigId);
                return null;
            }

            DriverManagerDataSource dataSource = new DriverManagerDataSource();
            dataSource.setUrl(dataSourceConfig.getUrl());
            dataSource.setUsername(dataSourceConfig.getUsername());
            dataSource.setPassword(dataSourceConfig.getPassword());

            return new JdbcTemplate(dataSource);
        } catch (Exception e) {
            log.error("[createJdbcTemplate][创建JdbcTemplate失败]", e);
            return null;
        }
    }

    /**
     * 构建错误结果
     */
    private CodegenSyncColumnToDBRespVO buildErrorResult(String errorMessage) {
        return CodegenSyncColumnToDBRespVO.builder()
                .successCount(0)
                .failCount(1)
                .successSqls(new ArrayList<>())
                .failSqls(List.of(CodegenSyncColumnToDBRespVO.FailSql.builder()
                        .sql("")
                        .reason(errorMessage)
                        .build()))
                .build();
    }

}
