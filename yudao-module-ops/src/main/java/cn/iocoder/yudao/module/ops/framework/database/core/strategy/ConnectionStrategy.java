package cn.iocoder.yudao.module.ops.framework.database.core.strategy;

import java.util.Map;

/**
 * 连接策略接口
 * <p>
 * 定义数据库连接和命令执行的策略
 * 支持不同的连接方式：直连、Docker SSH 等
 *
 * @author 芋道源码
 */
public interface ConnectionStrategy {

    /**
     * 测试连接
     * <p>
     * 验证连接配置是否正确，是否能够成功连接
     *
     * @return 是否连接成功
     */
    boolean testConnection();

    /**
     * 执行命令
     * <p>
     * 执行数据库相关命令，返回命令输出的字符串
     *
     * @param command 命令
     * @return 命令输出
     */
    String executeCommand(String command);

    /**
     * 执行命令并返回字节数组
     * <p>
     * 用于获取备份文件等二进制内容
     *
     * @param command 命令
     * @return 命令输出的字节数组
     */
    byte[] executeCommandForBytes(String command);

    /**
     * 执行命令并返回字节数组（支持环境变量）
     * <p>
     * 用于获取备份文件等二进制内容
     *
     * @param command 命令
     * @param env 环境变量
     * @return 命令输出的字节数组
     */
    byte[] executeCommandForBytes(String command, Map<String, String> env);

    /**
     * 关闭连接
     * <p>
     * 释放连接资源
     */
    void close();

}

