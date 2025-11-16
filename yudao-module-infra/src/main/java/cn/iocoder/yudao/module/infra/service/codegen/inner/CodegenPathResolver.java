package cn.iocoder.yudao.module.infra.service.codegen.inner;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 代码生成路径解析器
 * 负责解析生成代码的目标路径
 *
 * @author AI Assistant
 */
@Component
@Slf4j
public class CodegenPathResolver {

    /**
     * 后端项目路径配置键
     */
    private static final String CONFIG_KEY_BACKEND_PATH = "codegen.project.backend.path";

    /**
     * 前端项目路径配置键
     */
    private static final String CONFIG_KEY_FRONTEND_PATH = "codegen.project.frontend.path";

    @Resource
    private ConfigService configService;

    /**
     * 获取后端项目根路径
     *
     * @return 后端项目根路径
     */
    public String getBackendProjectPath() {
        String path = getConfigValue(CONFIG_KEY_BACKEND_PATH);
        if (StrUtil.isBlank(path)) {
            throw new IllegalStateException("后端项目路径未配置，请在【系统管理 -> 参数配置】中配置 " + CONFIG_KEY_BACKEND_PATH);
        }
        return normalizePath(path);
    }

    /**
     * 获取前端项目根路径
     *
     * @return 前端项目根路径
     */
    public String getFrontendProjectPath() {
        String path = getConfigValue(CONFIG_KEY_FRONTEND_PATH);
        if (StrUtil.isBlank(path)) {
            throw new IllegalStateException("前端项目路径未配置，请在【系统管理 -> 参数配置】中配置 " + CONFIG_KEY_FRONTEND_PATH);
        }
        return normalizePath(path);
    }

    /**
     * 解析后端文件的完整路径
     *
     * @param relativePath 相对路径，例如：yudao-module-system/src/main/java/.../UserController.java
     * @return 完整路径
     */
    public String resolveBackendFilePath(String relativePath) {
        String backendPath = getBackendProjectPath();
        return joinPath(backendPath, relativePath);
    }

    /**
     * 解析前端文件的完整路径
     *
     * @param relativePath 相对路径，例如：src/views/system/user/index.vue
     * @return 完整路径
     */
    public String resolveFrontendFilePath(String relativePath) {
        String frontendPath = getFrontendProjectPath();
        return joinPath(frontendPath, relativePath);
    }

    /**
     * 判断是否为后端文件
     *
     * @param filePath 文件路径
     * @return 是否为后端文件
     */
    public boolean isBackendFile(String filePath) {
        return filePath.endsWith(".java") || filePath.endsWith(".xml");
    }

    /**
     * 判断是否为前端文件
     *
     * @param filePath 文件路径
     * @return 是否为前端文件
     */
    public boolean isFrontendFile(String filePath) {
        return filePath.endsWith(".vue") || filePath.endsWith(".ts") || filePath.endsWith(".js");
    }

    /**
     * 判断是否为SQL文件
     *
     * @param filePath 文件路径
     * @return 是否为SQL文件
     */
    public boolean isSqlFile(String filePath) {
        return filePath.endsWith(".sql");
    }

    /**
     * 验证路径是否存在且可写
     *
     * @param path 路径
     * @return 是否有效
     */
    public boolean validatePath(String path) {
        if (StrUtil.isBlank(path)) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.isDirectory() && file.canWrite();
    }

    /**
     * 获取配置值
     *
     * @param key 配置键
     * @return 配置值
     */
    private String getConfigValue(String key) {
        ConfigDO config = configService.getConfigByKey(key);
        return config != null ? config.getValue() : null;
    }

    /**
     * 标准化路径（统一使用系统分隔符）
     *
     * @param path 路径
     * @return 标准化后的路径
     */
    private String normalizePath(String path) {
        if (StrUtil.isBlank(path)) {
            return path;
        }
        // 替换所有斜杠为系统分隔符
        path = path.replace("/", File.separator).replace("\\", File.separator);
        // 移除末尾的分隔符
        if (path.endsWith(File.separator)) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    /**
     * 拼接路径
     *
     * @param basePath     基础路径
     * @param relativePath 相对路径
     * @return 完整路径
     */
    private String joinPath(String basePath, String relativePath) {
        Path base = Paths.get(basePath);
        Path relative = Paths.get(relativePath);
        return base.resolve(relative).toString();
    }

}

