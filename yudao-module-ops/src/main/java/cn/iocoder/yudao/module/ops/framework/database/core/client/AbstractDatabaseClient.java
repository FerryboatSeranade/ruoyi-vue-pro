package cn.iocoder.yudao.module.ops.framework.database.core.client;

import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupOptions;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupResult;
import cn.iocoder.yudao.module.ops.framework.database.core.strategy.ConnectionStrategy;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 数据库客户端抽象基类
 * <p>
 * 提供通用的客户端功能实现，子类只需实现具体的备份逻辑
 *
 * @param <Config> 配置类型
 * @author 芋道源码
 */
@Slf4j
public abstract class AbstractDatabaseClient<Config extends DatabaseClientConfig> implements DatabaseClient {

    /**
     * 客户端 ID
     */
    protected Long id;

    /**
     * 客户端配置
     */
    protected volatile Config config;

    /**
     * 连接策略
     * 用于处理不同的连接方式（直连、Docker SSH 等）
     */
    protected ConnectionStrategy connectionStrategy;

    /**
     * 构造函数
     *
     * @param id     客户端 ID
     * @param config 客户端配置
     */
    public AbstractDatabaseClient(Long id, Config config) {
        this.id = id;
        this.config = config;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void refresh(DatabaseClientConfig config) {
        // 强制类型转换
        this.config = (Config) config;
        // 重新初始化
        this.init();
    }

    @Override
    public void init() {
        // 初始化连接策略
        this.connectionStrategy = createConnectionStrategy();
        // 子类可以重写此方法进行额外的初始化
        doInit();
    }

    /**
     * 创建连接策略
     * <p>
     * 根据配置创建对应的连接策略（直连或 Docker SSH）
     *
     * @return 连接策略
     */
    protected abstract ConnectionStrategy createConnectionStrategy();

    /**
     * 子类初始化方法
     * <p>
     * 子类可以重写此方法进行额外的初始化操作
     */
    protected void doInit() {
        // 默认空实现
    }

    @Override
    public void close() {
        // 关闭连接策略
        if (connectionStrategy != null) {
            connectionStrategy.close();
        }
        // 子类可以重写此方法进行额外的清理操作
        doClose();
    }

    /**
     * 子类关闭方法
     * <p>
     * 子类可以重写此方法进行额外的清理操作
     */
    protected void doClose() {
        // 默认空实现
    }

    @Override
    public BackupResult backup(BackupOptions options) {
        try {
            log.info("[backup][客户端({}) 开始备份，选项：{}]", id, options);
            // 执行具体的备份逻辑
            BackupResult result = doBackup(options);
            log.info("[backup][客户端({}) 备份完成，文件大小：{} 字节]", id, result.getFileSize());
            return result;
        } catch (Exception e) {
            log.error("[backup][客户端({}) 备份失败]", id, e);
            throw new RuntimeException("数据库备份失败：" + e.getMessage(), e);
        }
    }

    /**
     * 执行具体的备份逻辑
     * <p>
     * 由子类实现，根据不同数据库类型执行不同的备份命令
     *
     * @param options 备份选项
     * @return 备份结果
     */
    protected abstract BackupResult doBackup(BackupOptions options);

    /**
     * 执行命令
     * <p>
     * 通过连接策略执行命令，返回命令输出
     *
     * @param command 命令
     * @return 命令输出
     */
    protected String executeCommand(String command) {
        return connectionStrategy.executeCommand(command);
    }

    /**
     * 执行命令并返回字节数组
     * <p>
     * 用于获取备份文件内容
     *
     * @param command 命令
     * @return 命令输出的字节数组
     */
    protected byte[] executeCommandForBytes(String command) {
        return connectionStrategy.executeCommandForBytes(command);
    }

    /**
     * 执行命令并返回字节数组（支持环境变量）
     * <p>
     * 用于获取备份文件内容
     *
     * @param command 命令
     * @param env 环境变量
     * @return 命令输出的字节数组
     */
    protected byte[] executeCommandForBytes(String command, Map<String, String> env) {
        return connectionStrategy.executeCommandForBytes(command, env);
    }

}

