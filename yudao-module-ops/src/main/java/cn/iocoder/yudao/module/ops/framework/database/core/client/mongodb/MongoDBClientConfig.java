package cn.iocoder.yudao.module.ops.framework.database.core.client.mongodb;

import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * MongoDB 数据库客户端配置
 *
 * @author 芋道源码
 */
@Data
public class MongoDBClientConfig implements DatabaseClientConfig {

    /**
     * 连接方式
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.datasource.ConnectionTypeEnum}
     */
    @NotNull(message = "连接方式不能为空")
    private Integer connectionType;

    // ========== 直连配置 ==========

    /**
     * 主机地址
     */
    private String host;

    /**
     * 端口
     */
    private Integer port = 27017;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 认证数据库
     * 默认为 admin
     */
    private String authDatabase = "admin";

    // ========== Docker SSH 配置 ==========

    /**
     * SSH 主机地址
     */
    private String sshHost;

    /**
     * SSH 端口
     */
    private Integer sshPort = 22;

    /**
     * SSH 用户名
     */
    private String sshUsername;

    /**
     * SSH 密码
     */
    private String sshPassword;

    /**
     * SSH 私钥路径（可选，与密码二选一）
     */
    private String sshPrivateKeyPath;

    /**
     * 容器名称
     */
    private String containerName;

    /**
     * 容器 ID（可选，与容器名称二选一）
     */
    private String containerId;

    // ========== 备份工具配置 ==========

    /**
     * mongodump 工具路径
     * 默认为 mongodump，表示使用系统 PATH 中的 mongodump
     */
    private String mongodumpPath = "mongodump";

    /**
     * mongorestore 工具路径
     * 默认为 mongorestore，表示使用系统 PATH 中的 mongorestore
     */
    private String mongorestorePath = "mongorestore";

}

