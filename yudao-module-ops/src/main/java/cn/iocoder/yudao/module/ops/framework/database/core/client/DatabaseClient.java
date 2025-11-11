package cn.iocoder.yudao.module.ops.framework.database.core.client;

import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupOptions;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupResult;

import java.util.List;

/**
 * 数据库客户端接口
 * <p>
 * 定义数据库备份、恢复、连接测试等核心功能
 * 不同类型的数据库（MySQL、MongoDB 等）需要实现此接口
 *
 * @author 芋道源码
 */
public interface DatabaseClient {

    /**
     * 获取客户端 ID
     *
     * @return 客户端 ID
     */
    Long getId();

    /**
     * 初始化客户端
     * <p>
     * 在创建客户端后调用，用于初始化连接等资源
     */
    void init();

    /**
     * 刷新客户端配置
     * <p>
     * 当配置发生变化时调用，重新初始化客户端
     *
     * @param config 新的配置
     */
    void refresh(DatabaseClientConfig config);

    /**
     * 测试数据库连接
     * <p>
     * 用于验证配置是否正确，数据库是否可连接
     *
     * @return 是否连接成功
     */
    boolean testConnection();

    /**
     * 执行备份
     * <p>
     * 根据备份选项执行数据库备份，返回备份文件内容
     *
     * @param options 备份选项
     * @return 备份结果
     */
    BackupResult backup(BackupOptions options);

    /**
     * 获取数据库列表
     * <p>
     * 用于前端展示可选的数据库列表
     *
     * @return 数据库名称列表
     */
    List<String> getDatabaseList();

    /**
     * 获取表/集合列表
     * <p>
     * 用于前端展示指定数据库下的表或集合列表
     *
     * @param database 数据库名称
     * @return 表/集合名称列表
     */
    List<String> getTableList(String database);

    /**
     * 关闭客户端
     * <p>
     * 释放客户端占用的资源（如连接、文件句柄等）
     */
    void close();

}

