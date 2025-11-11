package cn.iocoder.yudao.module.ops.enums.datasource;

import cn.hutool.core.util.ArrayUtil;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClient;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig;
import cn.iocoder.yudao.module.ops.framework.database.core.client.mongodb.MongoDBClient;
import cn.iocoder.yudao.module.ops.framework.database.core.client.mongodb.MongoDBClientConfig;
import cn.iocoder.yudao.module.ops.framework.database.core.client.mysql.MySQLClient;
import cn.iocoder.yudao.module.ops.framework.database.core.client.mysql.MySQLClientConfig;
import lombok.Getter;

/**
 * 数据库类型枚举
 *
 * @author 芋道源码
 */
@Getter
public enum DatabaseTypeEnum {

    /**
     * MySQL 数据库
     */
    MYSQL(1, "MySQL", MySQLClientConfig.class, MySQLClient.class),

    /**
     * MongoDB 数据库
     */
    MONGODB(2, "MongoDB", MongoDBClientConfig.class, MongoDBClient.class),

    // 预留扩展
    /**
     * PostgreSQL 数据库（待实现）
     */
    POSTGRESQL(3, "PostgreSQL", null, null),

    /**
     * Redis 数据库（待实现）
     */
    REDIS(4, "Redis", null, null),

    /**
     * Oracle 数据库（待实现）
     */
    ORACLE(5, "Oracle", null, null);

    /**
     * 类型
     */
    private final Integer type;

    /**
     * 名称
     */
    private final String name;

    /**
     * 配置类
     */
    private final Class<? extends DatabaseClientConfig> configClass;

    /**
     * 客户端类
     */
    private final Class<? extends DatabaseClient> clientClass;

    /**
     * 构造函数
     */
    DatabaseTypeEnum(Integer type, String name,
                     Class<? extends DatabaseClientConfig> configClass,
                     Class<? extends DatabaseClient> clientClass) {
        this.type = type;
        this.name = name;
        this.configClass = configClass;
        this.clientClass = clientClass;
    }

    /**
     * 根据类型获取枚举
     *
     * @param type 类型
     * @return 枚举
     */
    public static DatabaseTypeEnum getByType(Integer type) {
        return ArrayUtil.firstMatch(o -> o.getType().equals(type), values());
    }

}

