package cn.iocoder.yudao.module.ops.framework.database.core.strategy;

import cn.hutool.core.io.IoUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 直连策略
 * <p>
 * 通过本地执行命令的方式直接连接数据库
 * 适用于数据库可以通过 IP 和端口直接访问的场景
 *
 * @author 芋道源码
 */
@Slf4j
public class DirectConnectionStrategy implements ConnectionStrategy {

    /**
     * 数据库主机地址
     */
    private final String host;

    /**
     * 数据库端口
     */
    private final Integer port;

    /**
     * 数据库用户名
     */
    private final String username;

    /**
     * 数据库密码
     */
    private final String password;

    /**
     * 构造函数
     *
     * @param host     主机地址
     * @param port     端口
     * @param username 用户名
     * @param password 密码
     */
    public DirectConnectionStrategy(String host, Integer port, String username, String password) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
    }

    @Override
    public boolean testConnection() {
        // 测试连接的具体实现由子类或调用方实现
        // 这里只是一个基础实现
        return true;
    }

    @Override
    public String executeCommand(String command) {
        try {
            log.info("[executeCommand][执行命令：{}]", command);

            // 创建进程执行命令
            Process process = Runtime.getRuntime().exec(command);

            // 读取标准输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            // 读取错误输出
            StringBuilder errorOutput = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("[executeCommand][命令执行失败，退出码：{}，错误信息：{}]", exitCode, errorOutput);
                throw new RuntimeException("命令执行失败：" + errorOutput);
            }

            log.info("[executeCommand][命令执行成功]");
            return output.toString();
        } catch (Exception e) {
            log.error("[executeCommand][命令执行异常]", e);
            throw new RuntimeException("命令执行异常：" + e.getMessage(), e);
        }
    }

    @Override
    public byte[] executeCommandForBytes(String command) {
        return executeCommandForBytes(command, null);
    }

    @Override
    public byte[] executeCommandForBytes(String command, Map<String, String> env) {
        try {
            log.info("[executeCommandForBytes][执行命令：{}]", command);
            if (env != null && !env.isEmpty()) {
                log.info("[executeCommandForBytes][环境变量：{}]", env);
            }

            // 使用 ProcessBuilder 执行命令（支持管道等特性）
            ProcessBuilder processBuilder = new ProcessBuilder();

            // 根据操作系统选择 shell
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                // Windows 系统使用 cmd.exe
                processBuilder.command("cmd.exe", "/c", command);
            } else {
                // Linux/Mac 系统使用 sh
                processBuilder.command("sh", "-c", command);
            }

            // 设置环境变量
            if (env != null && !env.isEmpty()) {
                processBuilder.environment().putAll(env);
            }

            // 启动进程
            Process process = processBuilder.start();

            // 读取标准输出为字节数组
            byte[] output;
            try (InputStream inputStream = process.getInputStream();
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                IoUtil.copy(inputStream, outputStream);
                output = outputStream.toByteArray();
            }

            // 读取错误输出（包括警告信息）
            StringBuilder errorOutput = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }

            // 等待命令执行完成
            int exitCode = process.waitFor();

            // 记录错误输出（可能包含警告）
            if (errorOutput.length() > 0) {
                log.warn("[executeCommandForBytes][命令输出警告/错误信息：{}]", errorOutput);
            }

            // 判断命令是否执行成功
            // 1. 退出码必须为 0
            // 2. 如果有错误输出，检查是否包含关键错误信息
            if (exitCode != 0 || (errorOutput.length() > 0 && containsError(errorOutput.toString()))) {
                log.error("[executeCommandForBytes][命令执行失败，退出码：{}，错误信息：{}]", exitCode, errorOutput);
                throw new RuntimeException("命令执行失败：" + errorOutput);
            }

            // 检查输出大小是否合理（备份文件通常至少几 KB）
            if (output.length < 100) {
                log.warn("[executeCommandForBytes][输出大小异常：{} 字节，可能备份失败]", output.length);
                // 如果输出太小且有错误信息，认为是失败
                if (errorOutput.length() > 0) {
                    throw new RuntimeException("备份失败，输出大小异常：" + output.length + " 字节，错误信息：" + errorOutput);
                }
            }

            log.info("[executeCommandForBytes][命令执行成功，输出大小：{} 字节]", output.length);
            return output;
        } catch (Exception e) {
            log.error("[executeCommandForBytes][命令执行异常]", e);
            throw new RuntimeException("命令执行异常：" + e.getMessage(), e);
        }
    }

    @Override
    public void close() {
        // 直连方式无需关闭连接
    }

    /**
     * 检查错误输出中是否包含关键错误信息
     *
     * @param errorOutput 错误输出
     * @return 是否包含错误
     */
    private boolean containsError(String errorOutput) {
        if (errorOutput == null || errorOutput.isEmpty()) {
            return false;
        }

        String lowerOutput = errorOutput.toLowerCase();

        // MySQL 常见错误关键字
        return lowerOutput.contains("access denied") ||
               lowerOutput.contains("error:") ||
               lowerOutput.contains("failed") ||
               lowerOutput.contains("cannot connect") ||
               lowerOutput.contains("connection refused") ||
               lowerOutput.contains("unknown database") ||
               lowerOutput.contains("table") && lowerOutput.contains("doesn't exist") ||
               lowerOutput.contains("syntax error");
    }

}

