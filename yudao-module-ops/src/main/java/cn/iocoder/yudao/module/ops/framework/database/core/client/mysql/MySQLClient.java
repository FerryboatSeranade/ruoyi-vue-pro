package cn.iocoder.yudao.module.ops.framework.database.core.client.mysql;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ops.enums.backup.BackupGranularityEnum;
import cn.iocoder.yudao.module.ops.enums.datasource.ConnectionTypeEnum;
import cn.iocoder.yudao.module.ops.framework.database.core.client.AbstractDatabaseClient;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupOptions;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupResult;
import cn.iocoder.yudao.module.ops.framework.database.core.strategy.ConnectionStrategy;
import cn.iocoder.yudao.module.ops.framework.database.core.strategy.DirectConnectionStrategy;
import cn.iocoder.yudao.module.ops.framework.database.core.strategy.DockerSSHConnectionStrategy;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MySQL 数据库客户端
 * <p>
 * 实现 MySQL 数据库的备份、恢复、连接测试等功能
 *
 * @author 芋道源码
 */
@Slf4j
public class MySQLClient extends AbstractDatabaseClient<MySQLClientConfig> {

    /**
     * 构造函数
     *
     * @param id     客户端 ID
     * @param config 客户端配置
     */
    public MySQLClient(Long id, MySQLClientConfig config) {
        super(id, config);
    }

    @Override
    protected ConnectionStrategy createConnectionStrategy() {
        // 根据连接方式创建对应的连接策略
        ConnectionTypeEnum connectionType = ConnectionTypeEnum.getByType(config.getConnectionType());
        if (connectionType == null) {
            throw new IllegalArgumentException("不支持的连接方式：" + config.getConnectionType());
        }

        log.info("[createConnectionStrategy][创建连接策略，连接方式：{}，Host：{}，Port：{}，Username：{}]",
                connectionType.getName(), config.getHost(), config.getPort(), config.getUsername());

        return switch (connectionType) {
            case DIRECT -> new DirectConnectionStrategy(
                    config.getHost(),
                    config.getPort(),
                    config.getUsername(),
                    config.getPassword()
            );
            case DOCKER_SSH -> new DockerSSHConnectionStrategy(
                    config.getSshHost(),
                    config.getSshPort(),
                    config.getSshUsername(),
                    config.getSshPassword(),
                    config.getSshPrivateKeyPath(),
                    config.getContainerName(),
                    config.getContainerId()
            );
        };
    }

    @Override
    public boolean testConnection() {
        try {
            // 如果是直连方式，使用 JDBC 测试连接
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return testJdbcConnection();
            }

            // 如果是 Docker SSH 方式，使用连接策略测试
            return connectionStrategy.testConnection();
        } catch (Exception e) {
            log.error("[testConnection][连接测试失败]", e);
            return false;
        }
    }

    /**
     * 使用 JDBC 测试连接
     *
     * @return 是否连接成功
     */
    private boolean testJdbcConnection() {
        String url = String.format("jdbc:mysql://%s:%d?useSSL=false&serverTimezone=UTC",
                config.getHost(), config.getPort());
        try (Connection conn = DriverManager.getConnection(url, config.getUsername(), config.getPassword())) {
            return conn.isValid(5); // 5 秒超时
        } catch (SQLException e) {
            // 记录详细的错误信息
            String errorMsg = String.format("JDBC连接测试失败 [host=%s, port=%d, user=%s]: %s",
                    config.getHost(), config.getPort(), config.getUsername(), e.getMessage());
            log.error("[testJdbcConnection][{}]", errorMsg, e);
            return false;
        } catch (Exception e) {
            log.error("[testJdbcConnection][JDBC 连接测试失败]", e);
            return false;
        }
    }

    @Override
    protected BackupResult doBackup(BackupOptions options) {
        // 构建 mysqldump 命令
        String command = buildMySQLDumpCommand(options);

        // 执行命令获取备份内容（不使用环境变量，密码已在命令中）
        byte[] content = executeCommandForBytes(command);

        // 构建备份结果
        BackupResult result = new BackupResult();
        result.setContent(content);
        result.setFileSize((long) content.length);
        result.setFileExtension(options.getCompress() ? ".sql.gz" : ".sql");

        // 设置备份详情
        Map<String, Object> backupInfo = new HashMap<>();
        backupInfo.put("granularity", options.getGranularity());
        backupInfo.put("databases", options.getDatabases());
        backupInfo.put("tables", options.getTables());
        result.setBackupInfo(backupInfo);

        return result;
    }

    /**
     * 构建 mysqldump 命令
     *
     * @param options 备份选项
     * @return mysqldump 命令
     */
    private String buildMySQLDumpCommand(BackupOptions options) {
        StringBuilder command = new StringBuilder();

        // 基础命令
        command.append(config.getMysqldumpPath());
        command.append(" -h ").append(config.getHost());
        command.append(" -P ").append(config.getPort());
        command.append(" -u ").append(config.getUsername());
        // 注意：-p 和密码之间不能有空格
        if (StrUtil.isNotBlank(config.getPassword())) {
            command.append(" -p").append(config.getPassword());
        }

        // 通用选项
        command.append(" --single-transaction"); // 保证数据一致性
        command.append(" --routines"); // 包含存储过程和函数
        command.append(" --triggers"); // 包含触发器
        command.append(" --events"); // 包含事件

        // 根据备份粒度添加参数
        BackupGranularityEnum granularity = BackupGranularityEnum.getByGranularity(options.getGranularity());
        if (granularity != null) {
            switch (granularity) {
                case INSTANCE -> {
                    // 实例级别：备份所有数据库
                    command.append(" --all-databases");
                }
                case DATABASE -> {
                    // 数据库级别：备份指定数据库
                    if (CollUtil.isNotEmpty(options.getDatabases())) {
                        command.append(" --databases");
                        options.getDatabases().forEach(db -> command.append(" ").append(db));
                    }
                }
                case TABLE -> {
                    // 表级别：备份指定表
                    if (MapUtil.isNotEmpty(options.getTables())) {
                        options.getTables().forEach((db, tables) -> {
                            command.append(" ").append(db);
                            tables.forEach(table -> command.append(" ").append(table));
                        });
                    }
                }
            }
        }

        // 压缩选项
        if (Boolean.TRUE.equals(options.getCompress())) {
            command.append(" | gzip");
        }

        return command.toString();
    }

    @Override
    public List<String> getDatabaseList() {
        try {
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return getDatabaseListByJdbc();
            } else {
                return getDatabaseListByCommand();
            }
        } catch (Exception e) {
            log.error("[getDatabaseList][获取数据库列表失败]", e);
            throw new RuntimeException("获取数据库列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 通过 JDBC 获取数据库列表
     *
     * @return 数据库列表
     */
    private List<String> getDatabaseListByJdbc() throws Exception {
        String url = String.format("jdbc:mysql://%s:%d?useSSL=false&serverTimezone=UTC",
                config.getHost(), config.getPort());
        List<String> databases = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, config.getUsername(), config.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW DATABASES")) {

            while (rs.next()) {
                String dbName = rs.getString(1);
                // 过滤系统数据库
                if (!isSystemDatabase(dbName)) {
                    databases.add(dbName);
                }
            }
        }

        return databases;
    }

    /**
     * 通过命令获取数据库列表
     *
     * @return 数据库列表
     */
    private List<String> getDatabaseListByCommand() {
        String command = String.format("%s -h%s -P%d -u%s -p%s -e \"SHOW DATABASES\"",
                config.getMysqlPath(), config.getHost(), config.getPort(),
                config.getUsername(), config.getPassword());

        String output = executeCommand(command);
        List<String> databases = new ArrayList<>();

        // 解析输出
        String[] lines = output.split("\n");
        for (int i = 1; i < lines.length; i++) { // 跳过第一行（表头）
            String dbName = lines[i].trim();
            if (!isSystemDatabase(dbName)) {
                databases.add(dbName);
            }
        }

        return databases;
    }

    @Override
    public List<String> getTableList(String database) {
        try {
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return getTableListByJdbc(database);
            } else {
                return getTableListByCommand(database);
            }
        } catch (Exception e) {
            log.error("[getTableList][获取表列表失败，数据库：{}]", database, e);
            throw new RuntimeException("获取表列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 通过 JDBC 获取表列表
     *
     * @param database 数据库名称
     * @return 表列表
     */
    private List<String> getTableListByJdbc(String database) throws Exception {
        String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                config.getHost(), config.getPort(), database);
        List<String> tables = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, config.getUsername(), config.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW TABLES")) {

            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        }

        return tables;
    }

    /**
     * 通过命令获取表列表
     *
     * @param database 数据库名称
     * @return 表列表
     */
    private List<String> getTableListByCommand(String database) {
        String command = String.format("%s -h%s -P%d -u%s -p%s -D%s -e \"SHOW TABLES\"",
                config.getMysqlPath(), config.getHost(), config.getPort(),
                config.getUsername(), config.getPassword(), database);

        String output = executeCommand(command);
        List<String> tables = new ArrayList<>();

        // 解析输出
        String[] lines = output.split("\n");
        for (int i = 1; i < lines.length; i++) { // 跳过第一行（表头）
            tables.add(lines[i].trim());
        }

        return tables;
    }

    /**
     * 判断是否为系统数据库
     *
     * @param dbName 数据库名称
     * @return 是否为系统数据库
     */
    private boolean isSystemDatabase(String dbName) {
        return "information_schema".equalsIgnoreCase(dbName)
                || "mysql".equalsIgnoreCase(dbName)
                || "performance_schema".equalsIgnoreCase(dbName)
                || "sys".equalsIgnoreCase(dbName);
    }

}

