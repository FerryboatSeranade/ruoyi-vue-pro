package cn.iocoder.yudao.module.ops.framework.database.core.strategy;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Docker SSH 连接策略
 * <p>
 * 通过 SSH 连接到宿主机，然后进入 Docker 容器执行命令
 * 适用于数据库运行在 Docker 容器中，且端口未对外暴露的场景
 *
 * @author 芋道源码
 */
@Slf4j
public class DockerSSHConnectionStrategy implements ConnectionStrategy {

    /**
     * SSH 主机地址
     */
    private final String sshHost;

    /**
     * SSH 端口
     */
    private final Integer sshPort;

    /**
     * SSH 用户名
     */
    private final String sshUsername;

    /**
     * SSH 密码
     */
    private final String sshPassword;

    /**
     * SSH 私钥路径（可选）
     */
    private final String sshPrivateKeyPath;

    /**
     * Docker 容器名称
     */
    private final String containerName;

    /**
     * Docker 容器 ID（可选）
     */
    private final String containerId;

    /**
     * JSch Session
     */
    private Session session;

    /**
     * 构造函数
     *
     * @param sshHost           SSH 主机地址
     * @param sshPort           SSH 端口
     * @param sshUsername       SSH 用户名
     * @param sshPassword       SSH 密码
     * @param sshPrivateKeyPath SSH 私钥路径
     * @param containerName     容器名称
     * @param containerId       容器 ID
     */
    public DockerSSHConnectionStrategy(String sshHost, Integer sshPort, String sshUsername,
                                       String sshPassword, String sshPrivateKeyPath,
                                       String containerName, String containerId) {
        this.sshHost = sshHost;
        this.sshPort = sshPort;
        this.sshUsername = sshUsername;
        this.sshPassword = sshPassword;
        this.sshPrivateKeyPath = sshPrivateKeyPath;
        this.containerName = containerName;
        this.containerId = containerId;
    }

    /**
     * 建立 SSH 连接
     *
     * @return SSH Session
     */
    private Session getSession() {
        try {
            if (session == null || !session.isConnected()) {
                JSch jsch = new JSch();

                // 如果提供了私钥路径，使用私钥认证
                if (StrUtil.isNotBlank(sshPrivateKeyPath)) {
                    jsch.addIdentity(sshPrivateKeyPath);
                }

                // 创建 Session
                session = jsch.getSession(sshUsername, sshHost, sshPort);

                // 如果提供了密码，设置密码
                if (StrUtil.isNotBlank(sshPassword)) {
                    session.setPassword(sshPassword);
                }

                // 配置 Session
                session.setConfig("StrictHostKeyChecking", "no");
                session.setTimeout(30000); // 30 秒超时

                // 连接
                session.connect();
                log.info("[getSession][SSH 连接成功，主机：{}:{}]", sshHost, sshPort);
            }
            return session;
        } catch (Exception e) {
            log.error("[getSession][SSH 连接失败]", e);
            throw new RuntimeException("SSH 连接失败：" + e.getMessage(), e);
        }
    }

    @Override
    public boolean testConnection() {
        try {
            Session testSession = getSession();
            return testSession != null && testSession.isConnected();
        } catch (Exception e) {
            log.error("[testConnection][连接测试失败]", e);
            return false;
        }
    }

    @Override
    public String executeCommand(String command) {
        // 构建 Docker 命令
        String dockerCommand = buildDockerCommand(command);
        return executeSSHCommand(dockerCommand, false);
    }

    @Override
    public byte[] executeCommandForBytes(String command) {
        return executeCommandForBytes(command, null);
    }

    @Override
    public byte[] executeCommandForBytes(String command, Map<String, String> env) {
        // 构建 Docker 命令（环境变量在 Docker 命令中设置）
        String dockerCommand = buildDockerCommand(command, env);
        String result = executeSSHCommand(dockerCommand, true);
        return result.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 构建 Docker 命令
     * <p>
     * 将原始命令包装成 docker exec 命令
     *
     * @param command 原始命令
     * @return Docker 命令
     */
    private String buildDockerCommand(String command) {
        return buildDockerCommand(command, null);
    }

    /**
     * 构建 Docker 命令（支持环境变量）
     * <p>
     * 将原始命令包装成 docker exec 命令
     *
     * @param command 原始命令
     * @param env 环境变量
     * @return Docker 命令
     */
    private String buildDockerCommand(String command, Map<String, String> env) {
        // 确定使用容器名称还是容器 ID
        String container = StrUtil.isNotBlank(containerName) ? containerName : containerId;
        if (StrUtil.isBlank(container)) {
            throw new IllegalArgumentException("容器名称和容器 ID 不能同时为空");
        }

        // 构建环境变量参数
        StringBuilder envArgs = new StringBuilder();
        if (env != null && !env.isEmpty()) {
            for (Map.Entry<String, String> entry : env.entrySet()) {
                envArgs.append(" -e ").append(entry.getKey()).append("=").append(entry.getValue());
            }
        }

        // 构建 docker exec 命令
        return String.format("docker exec%s %s sh -c \"%s\"", envArgs, container, command);
    }

    /**
     * 执行 SSH 命令
     *
     * @param command 命令
     * @param binary  是否为二进制输出
     * @return 命令输出
     */
    private String executeSSHCommand(String command, boolean binary) {
        ChannelExec channel = null;
        try {
            log.info("[executeSSHCommand][执行 SSH 命令：{}]", command);

            // 获取 Session
            Session currentSession = getSession();

            // 打开 Exec Channel
            channel = (ChannelExec) currentSession.openChannel("exec");
            channel.setCommand(command);

            // 获取输入流和错误流
            InputStream inputStream = channel.getInputStream();
            InputStream errorStream = channel.getErrStream();

            // 连接 Channel
            channel.connect();

            // 读取输出
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            IoUtil.copy(inputStream, outputStream);

            // 读取错误输出
            ByteArrayOutputStream errorOutputStream = new ByteArrayOutputStream();
            IoUtil.copy(errorStream, errorOutputStream);

            // 等待命令执行完成
            while (!channel.isClosed()) {
                Thread.sleep(100);
            }

            // 检查退出状态
            int exitStatus = channel.getExitStatus();
            if (exitStatus != 0) {
                String errorOutput = errorOutputStream.toString(StandardCharsets.UTF_8);
                log.error("[executeSSHCommand][命令执行失败，退出码：{}，错误信息：{}]", exitStatus, errorOutput);
                throw new RuntimeException("命令执行失败：" + errorOutput);
            }

            String output = outputStream.toString(StandardCharsets.UTF_8);
            log.info("[executeSSHCommand][命令执行成功，输出大小：{} 字节]", output.length());
            return output;
        } catch (Exception e) {
            log.error("[executeSSHCommand][命令执行异常]", e);
            throw new RuntimeException("命令执行异常：" + e.getMessage(), e);
        } finally {
            if (channel != null) {
                channel.disconnect();
            }
        }
    }

    @Override
    public void close() {
        if (session != null && session.isConnected()) {
            session.disconnect();
            log.info("[close][SSH 连接已关闭]");
        }
    }

}

