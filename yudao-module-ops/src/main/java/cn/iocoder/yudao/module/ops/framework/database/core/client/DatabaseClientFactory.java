package cn.iocoder.yudao.module.ops.framework.database.core.client;

import cn.iocoder.yudao.module.ops.enums.datasource.DatabaseTypeEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据库客户端工厂
 * <p>
 * 负责创建不同类型的数据库客户端实例
 *
 * @author 芋道源码
 */
@Slf4j
public class DatabaseClientFactory {

    /**
     * 创建数据库客户端
     *
     * @param id     客户端 ID
     * @param dbType 数据库类型
     * @param config 客户端配置
     * @return 数据库客户端实例
     */
    public DatabaseClient createDatabaseClient(Long id, Integer dbType, DatabaseClientConfig config) {
        // 获取数据库类型枚举
        DatabaseTypeEnum typeEnum = DatabaseTypeEnum.getByType(dbType);
        if (typeEnum == null) {
            throw new IllegalArgumentException("不支持的数据库类型：" + dbType);
        }

        // 检查客户端类是否已实现
        Class<? extends DatabaseClient> clientClass = typeEnum.getClientClass();
        if (clientClass == null) {
            throw new IllegalArgumentException("数据库类型 " + typeEnum.getName() + " 暂未实现");
        }

        try {
            // 通过反射创建客户端实例
            // 假设所有客户端都有一个构造函数：(Long id, Config config)
            DatabaseClient client = clientClass
                    .getConstructor(Long.class, typeEnum.getConfigClass())
                    .newInstance(id, config);

            // 初始化客户端
            client.init();

            log.info("[createDatabaseClient][创建数据库客户端成功，ID：{}，类型：{}]", id, typeEnum.getName());
            return client;
        } catch (Exception e) {
            log.error("[createDatabaseClient][创建数据库客户端失败，ID：{}，类型：{}]", id, typeEnum.getName(), e);
            throw new RuntimeException("创建数据库客户端失败：" + e.getMessage(), e);
        }
    }

}

