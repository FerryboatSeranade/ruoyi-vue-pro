package cn.iocoder.yudao.module.ops.framework.database.core.client.mongodb;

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
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MongoDB 数据库客户端
 * <p>
 * 实现 MongoDB 数据库的备份、恢复、连接测试等功能
 *
 * @author 芋道源码
 */
@Slf4j
public class MongoDBClient extends AbstractDatabaseClient<MongoDBClientConfig> {

    /**
     * 构造函数
     *
     * @param id     客户端 ID
     * @param config 客户端配置
     */
    public MongoDBClient(Long id, MongoDBClientConfig config) {
        super(id, config);
    }

    @Override
    protected ConnectionStrategy createConnectionStrategy() {
        // 根据连接方式创建对应的连接策略
        ConnectionTypeEnum connectionType = ConnectionTypeEnum.getByType(config.getConnectionType());
        if (connectionType == null) {
            throw new IllegalArgumentException("不支持的连接方式：" + config.getConnectionType());
        }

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
            // 如果是直连方式，使用 MongoDB Driver 测试连接
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return testMongoConnection();
            }

            // 如果是 Docker SSH 方式，使用连接策略测试
            return connectionStrategy.testConnection();
        } catch (Exception e) {
            log.error("[testConnection][连接测试失败]", e);
            return false;
        }
    }

    /**
     * 使用 MongoDB Driver 测试连接
     *
     * @return 是否连接成功
     */
    private boolean testMongoConnection() {
        String connectionString = buildMongoConnectionString();
        try (MongoClient mongoClient = MongoClients.create(connectionString)) {
            // 尝试列出数据库，验证连接
            mongoClient.listDatabaseNames().first();
            return true;
        } catch (Exception e) {
            log.error("[testMongoConnection][MongoDB 连接测试失败]", e);
            return false;
        }
    }

    /**
     * 构建 MongoDB 连接字符串
     *
     * @return 连接字符串
     */
    private String buildMongoConnectionString() {
        StringBuilder connectionString = new StringBuilder("mongodb://");

        // 添加用户名和密码
        if (StrUtil.isNotBlank(config.getUsername())) {
            connectionString.append(config.getUsername());
            if (StrUtil.isNotBlank(config.getPassword())) {
                connectionString.append(":").append(config.getPassword());
            }
            connectionString.append("@");
        }

        // 添加主机和端口
        connectionString.append(config.getHost()).append(":").append(config.getPort());

        // 添加认证数据库
        if (StrUtil.isNotBlank(config.getAuthDatabase())) {
            connectionString.append("/?authSource=").append(config.getAuthDatabase());
        }

        return connectionString.toString();
    }

    @Override
    protected BackupResult doBackup(BackupOptions options) {
        // 构建 mongodump 命令
        String command = buildMongoDumpCommand(options);

        // 执行命令获取备份内容
        byte[] content = executeCommandForBytes(command);

        // 构建备份结果
        BackupResult result = new BackupResult();
        result.setContent(content);
        result.setFileSize((long) content.length);
        result.setFileExtension(options.getCompress() ? ".archive.gz" : ".archive");

        // 设置备份详情
        Map<String, Object> backupInfo = new HashMap<>();
        backupInfo.put("granularity", options.getGranularity());
        backupInfo.put("databases", options.getDatabases());
        backupInfo.put("collections", options.getTables());
        result.setBackupInfo(backupInfo);

        return result;
    }

    /**
     * 构建 mongodump 命令
     *
     * @param options 备份选项
     * @return mongodump 命令
     */
    private String buildMongoDumpCommand(BackupOptions options) {
        StringBuilder command = new StringBuilder();

        // 基础命令
        command.append(config.getMongodumpPath());
        command.append(" --host=").append(config.getHost());
        command.append(" --port=").append(config.getPort());

        // 用户名和密码
        if (StrUtil.isNotBlank(config.getUsername())) {
            command.append(" --username=").append(config.getUsername());
        }
        if (StrUtil.isNotBlank(config.getPassword())) {
            command.append(" --password=").append(config.getPassword());
        }

        // 认证数据库
        if (StrUtil.isNotBlank(config.getAuthDatabase())) {
            command.append(" --authenticationDatabase=").append(config.getAuthDatabase());
        }

        // 输出到标准输出（用于获取备份内容）
        command.append(" --archive");

        // 根据备份粒度添加参数
        BackupGranularityEnum granularity = BackupGranularityEnum.getByGranularity(options.getGranularity());
        if (granularity != null) {
            switch (granularity) {
                case INSTANCE -> {
                    // 实例级别：备份所有数据库（默认行为）
                }
                case DATABASE -> {
                    // 数据库级别：备份指定数据库
                    if (CollUtil.isNotEmpty(options.getDatabases())) {
                        // mongodump 一次只能备份一个数据库
                        String database = options.getDatabases().get(0);
                        command.append(" --db=").append(database);
                    }
                }
                case TABLE -> {
                    // 集合级别：备份指定集合
                    if (MapUtil.isNotEmpty(options.getTables())) {
                        options.getTables().forEach((db, collections) -> {
                            command.append(" --db=").append(db);
                            if (CollUtil.isNotEmpty(collections)) {
                                // mongodump 一次只能备份一个集合
                                String collection = collections.get(0);
                                command.append(" --collection=").append(collection);
                            }
                        });
                    }
                }
            }
        }

        // 压缩选项
        if (Boolean.TRUE.equals(options.getCompress())) {
            command.append(" --gzip");
        }

        return command.toString();
    }

    @Override
    public List<String> getDatabaseList() {
        try {
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return getDatabaseListByDriver();
            } else {
                return getDatabaseListByCommand();
            }
        } catch (Exception e) {
            log.error("[getDatabaseList][获取数据库列表失败]", e);
            throw new RuntimeException("获取数据库列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 通过 MongoDB Driver 获取数据库列表
     *
     * @return 数据库列表
     */
    private List<String> getDatabaseListByDriver() {
        String connectionString = buildMongoConnectionString();
        List<String> databases = new ArrayList<>();

        try (MongoClient mongoClient = MongoClients.create(connectionString)) {
            MongoIterable<String> dbNames = mongoClient.listDatabaseNames();
            for (String dbName : dbNames) {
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
        String command = String.format("mongo --host %s --port %d --username %s --password %s --authenticationDatabase %s --eval \"db.adminCommand('listDatabases')\"",
                config.getHost(), config.getPort(), config.getUsername(), config.getPassword(), config.getAuthDatabase());

        String output = executeCommand(command);
        // 解析输出（简化实现，实际应该解析 JSON）
        List<String> databases = new ArrayList<>();
        // TODO: 解析 JSON 输出
        return databases;
    }

    @Override
    public List<String> getTableList(String database) {
        try {
            if (ConnectionTypeEnum.DIRECT.getType().equals(config.getConnectionType())) {
                return getCollectionListByDriver(database);
            } else {
                return getCollectionListByCommand(database);
            }
        } catch (Exception e) {
            log.error("[getTableList][获取集合列表失败，数据库：{}]", database, e);
            throw new RuntimeException("获取集合列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 通过 MongoDB Driver 获取集合列表
     *
     * @param database 数据库名称
     * @return 集合列表
     */
    private List<String> getCollectionListByDriver(String database) {
        String connectionString = buildMongoConnectionString();
        List<String> collections = new ArrayList<>();

        try (MongoClient mongoClient = MongoClients.create(connectionString)) {
            MongoDatabase db = mongoClient.getDatabase(database);
            MongoIterable<String> collectionNames = db.listCollectionNames();
            for (String collectionName : collectionNames) {
                collections.add(collectionName);
            }
        }

        return collections;
    }

    /**
     * 通过命令获取集合列表
     *
     * @param database 数据库名称
     * @return 集合列表
     */
    private List<String> getCollectionListByCommand(String database) {
        String command = String.format("mongo --host %s --port %d --username %s --password %s --authenticationDatabase %s %s --eval \"db.getCollectionNames()\"",
                config.getHost(), config.getPort(), config.getUsername(), config.getPassword(), config.getAuthDatabase(), database);

        String output = executeCommand(command);
        // 解析输出（简化实现，实际应该解析 JSON）
        List<String> collections = new ArrayList<>();
        // TODO: 解析 JSON 输出
        return collections;
    }

    /**
     * 判断是否为系统数据库
     *
     * @param dbName 数据库名称
     * @return 是否为系统数据库
     */
    private boolean isSystemDatabase(String dbName) {
        return "admin".equalsIgnoreCase(dbName)
                || "local".equalsIgnoreCase(dbName)
                || "config".equalsIgnoreCase(dbName);
    }

}

