package cn.iocoder.yudao.module.infra.service.codegen.inner;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.io.File;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 代码生成错误码管理器
 * 负责自动添加错误码到 ErrorCodeConstants
 *
 * @author AI Assistant
 */
@Component
@Slf4j
public class CodegenErrorCodeManager {

    @Resource
    private CodegenPathResolver pathResolver;

    @Resource
    private ConfigService configService;

    /**
     * 配置键：是否启用自动添加错误码
     */
    private static final String CONFIG_KEY_AUTO_ADD_ERROR_CODE = "codegen.auto.add.error.code.enabled";

    /**
     * 错误码基础编号：1_001_004_xxx
     * 1: 业务错误
     * 001: infra 模块
     * 004: codegen 子模块
     */
    private static final int ERROR_CODE_BASE = 1_001_004_000;

    /**
     * 预定义的错误消息映射
     */
    private static final Map<String, String> ERROR_MESSAGES = new HashMap<>();

    static {
        ERROR_MESSAGES.put("CODEGEN_BACKEND_PATH_NOT_CONFIGURED", "代码生成后端项目路径未配置");
        ERROR_MESSAGES.put("CODEGEN_FRONTEND_PATH_NOT_CONFIGURED", "代码生成前端项目路径未配置");
        ERROR_MESSAGES.put("CODEGEN_FILE_WRITE_FAILED", "代码生成文件写入失败");
        ERROR_MESSAGES.put("CODEGEN_SQL_EXECUTE_FAILED", "代码生成SQL执行失败");
        ERROR_MESSAGES.put("CODEGEN_BACKUP_FAILED", "代码生成备份失败");
        ERROR_MESSAGES.put("CODEGEN_PATH_INVALID", "代码生成路径无效");
    }

    /**
     * 自动添加错误码
     *
     * @param generatedCodes 生成的代码
     */
    public void autoAddErrorCodes(Map<String, String> generatedCodes) {
        try {
            log.info("[autoAddErrorCodes][========== 错误码自动添加检查开始 ==========]");

            // 检查是否启用
            if (!isEnabled()) {
                log.warn("[autoAddErrorCodes][⚠️ 自动添加错误码功能未启用，请在【基础设施】→【参数配置】中设置 {} = true]", CONFIG_KEY_AUTO_ADD_ERROR_CODE);
                return;
            }

            log.info("[autoAddErrorCodes][✅ 功能已启用]");

            // 1. 提取模块名
            String moduleName = extractModuleName(generatedCodes);
            if (moduleName == null) {
                log.warn("[autoAddErrorCodes][⚠️ 无法提取模块名，跳过]");
                return;
            }
            log.info("[autoAddErrorCodes][检测到模块名: {}]", moduleName);

            // 2. 提取错误码引用
            Set<String> errorCodeNames = extractErrorCodeNames(generatedCodes);
            if (errorCodeNames.isEmpty()) {
                log.info("[autoAddErrorCodes][ℹ️ 未发现错误码引用，跳过]");
                return;
            }

            log.info("[autoAddErrorCodes][检测到 {} 个错误码引用: {}]", errorCodeNames.size(), errorCodeNames);

            // 3. 获取目标模块的 ErrorCodeConstants.java 路径
            String filePath = getErrorCodeConstantsPath(moduleName);
            log.info("[autoAddErrorCodes][目标文件路径: {}]", filePath);

            if (!FileUtil.exist(filePath)) {
                log.warn("[autoAddErrorCodes][ErrorCodeConstants.java 不存在: {}，尝试创建]", filePath);
                createErrorCodeConstantsFile(filePath, moduleName);
            }

            String content = FileUtil.readUtf8String(filePath);

            // 3. 过滤出不存在的错误码
            Set<String> missingCodes = errorCodeNames.stream()
                    .filter(name -> !content.contains("ErrorCode " + name + " ="))
                    .collect(Collectors.toSet());

            if (missingCodes.isEmpty()) {
                log.info("[autoAddErrorCodes][所有错误码已存在，无需添加]");
                log.info("[autoAddErrorCodes][========== 错误码自动添加结束 ==========]");
                return;
            }

            log.info("[autoAddErrorCodes][需要添加 {} 个新错误码: {}]", missingCodes.size(), missingCodes);

            // 4. 备份原文件
            backupFile(filePath);

            // 5. 生成错误码定义
            int nextCode = getNextErrorCode(content);
            log.info("[autoAddErrorCodes][起始错误码编号: {}]", nextCode);

            StringBuilder newCodes = new StringBuilder();
            newCodes.append("\n    // ========== 代码生成 - 自动添加 ==========\n");

            List<String> sortedCodes = new ArrayList<>(missingCodes);
            Collections.sort(sortedCodes);

            for (String codeName : sortedCodes) {
                String message = getErrorMessage(codeName);
                String errorCodeDef = String.format("ErrorCode %s = new ErrorCode(%d, \"%s\");",
                        codeName, nextCode, message);
                newCodes.append("    ").append(errorCodeDef).append("\n");
                log.info("[autoAddErrorCodes][  → {} = {} (编号: {})]", codeName, message, nextCode);
                nextCode++;
            }

            // 6. 追加到文件末尾（在最后一个 } 之前）
            int lastBrace = content.lastIndexOf("}");
            if (lastBrace == -1) {
                log.error("[autoAddErrorCodes][ErrorCodeConstants.java 格式错误，找不到结束大括号]");
                return;
            }

            String newContent = content.substring(0, lastBrace) +
                    newCodes.toString() +
                    content.substring(lastBrace);

            // 7. 写回文件
            FileUtil.writeUtf8String(newContent, filePath);

            log.info("[autoAddErrorCodes][✅ 成功添加 {} 个错误码到: {}]", missingCodes.size(), filePath);
            log.info("[autoAddErrorCodes][========== 错误码自动添加结束 ==========]");

        } catch (Exception e) {
            log.error("[autoAddErrorCodes][自动添加错误码失败，请手动添加]", e);
            // 不抛异常，不影响主流程
        }
    }

    /**
     * 检查是否启用自动添加错误码
     */
    private boolean isEnabled() {
        ConfigDO config = configService.getConfigByKey(CONFIG_KEY_AUTO_ADD_ERROR_CODE);
        String value = config != null ? config.getValue() : null;
        return "true".equalsIgnoreCase(value);
    }

    /**
     * 提取错误码名称
     * 支持两种形式：
     * 1. ErrorCodeConstants.XXX（带类名）
     * 2. throw exception(XXX)（静态导入后）
     */
    private Set<String> extractErrorCodeNames(Map<String, String> codes) {
        Set<String> names = new HashSet<>();

        // 模式1：ErrorCodeConstants.XXX
        Pattern pattern1 = Pattern.compile("ErrorCodeConstants\\.([A-Z_]+)");

        // 模式2：throw exception(XXX) 或 throw exception(XXX, ...)
        // 匹配 throw exception( 后面的大写字母和下划线组成的错误码名称
        Pattern pattern2 = Pattern.compile("throw\\s+exception\\(\\s*([A-Z][A-Z_0-9]*)");

        for (Map.Entry<String, String> entry : codes.entrySet()) {
            String filePath = entry.getKey();
            String code = entry.getValue();

            // 只处理 Java 文件
            if (!filePath.endsWith(".java")) {
                continue;
            }

            // 提取模式1：ErrorCodeConstants.XXX
            Matcher matcher1 = pattern1.matcher(code);
            while (matcher1.find()) {
                names.add(matcher1.group(1));
            }

            // 提取模式2：throw exception(XXX)
            Matcher matcher2 = pattern2.matcher(code);
            while (matcher2.find()) {
                String errorCodeName = matcher2.group(1);
                // 过滤掉一些常见的非错误码变量（如：id, name, code 等）
                // 错误码通常是全大写+下划线，且长度 > 3
                if (errorCodeName.length() > 3 && errorCodeName.contains("_")) {
                    names.add(errorCodeName);
                }
            }
        }

        log.debug("[extractErrorCodeNames][提取到的原始错误码: {}]", names);
        return names;
    }

    /**
     * 提取模块名
     * 从生成的代码中提取模块名，例如从：
     * import static cn.iocoder.yudao.module.ops.enums.ErrorCodeConstants.*;
     * 提取出：ops
     */
    private String extractModuleName(Map<String, String> codes) {
        Pattern pattern = Pattern.compile("import\\s+static\\s+cn\\.iocoder\\.yudao\\.module\\.(\\w+)\\.enums\\.ErrorCodeConstants\\.\\*;");

        for (String code : codes.values()) {
            Matcher matcher = pattern.matcher(code);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }

        // 如果没有找到静态导入，尝试查找普通导入
        Pattern pattern2 = Pattern.compile("import\\s+cn\\.iocoder\\.yudao\\.module\\.(\\w+)\\.enums\\.ErrorCodeConstants;");
        for (String code : codes.values()) {
            Matcher matcher = pattern2.matcher(code);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }

        return null;
    }

    /**
     * 获取 ErrorCodeConstants.java 路径
     *
     * @param moduleName 模块名，例如：ops, system, infra
     * @return ErrorCodeConstants.java 的完整路径
     */
    private String getErrorCodeConstantsPath(String moduleName) {
        // 获取当前项目根路径
        String currentPath = System.getProperty("user.dir");
        return currentPath + File.separator + "yudao-module-" + moduleName + File.separator +
                "src" + File.separator + "main" + File.separator + "java" + File.separator +
                "cn" + File.separator + "iocoder" + File.separator + "yudao" + File.separator +
                "module" + File.separator + moduleName + File.separator + "enums" + File.separator +
                "ErrorCodeConstants.java";
    }

    /**
     * 创建 ErrorCodeConstants.java 文件
     *
     * @param filePath 文件路径
     * @param moduleName 模块名
     */
    private void createErrorCodeConstantsFile(String filePath, String moduleName) {
        try {
            // 确保目录存在
            FileUtil.mkParentDirs(filePath);

            // 生成文件内容
            String content = String.format(
                "package cn.iocoder.yudao.module.%s.enums;\n\n" +
                "import cn.iocoder.yudao.framework.common.exception.ErrorCode;\n\n" +
                "/**\n" +
                " * %s 错误码枚举类\n" +
                " *\n" +
                " * %s 模块，使用 1-xxx-000-000 段\n" +
                " */\n" +
                "public interface ErrorCodeConstants {\n\n" +
                "    // ========== 代码生成 - 自动添加 ==========\n\n" +
                "}\n",
                moduleName,
                moduleName.substring(0, 1).toUpperCase() + moduleName.substring(1),
                moduleName
            );

            // 写入文件
            FileUtil.writeUtf8String(content, filePath);
            log.info("[createErrorCodeConstantsFile][✅ 成功创建 ErrorCodeConstants.java: {}]", filePath);
        } catch (Exception e) {
            log.error("[createErrorCodeConstantsFile][创建 ErrorCodeConstants.java 失败: {}]", filePath, e);
        }
    }

    /**
     * 获取下一个可用的错误码编号
     */
    private int getNextErrorCode(String content) {
        // 匹配任意模块的错误码格式：1_xxx_xxx_xxx
        Pattern pattern = Pattern.compile("1_(\\d{3})_(\\d{3})_(\\d{3})");
        Matcher matcher = pattern.matcher(content);

        int maxCode = 0;
        while (matcher.find()) {
            int code = Integer.parseInt(matcher.group(3));
            maxCode = Math.max(maxCode, code);
        }

        // 如果没有找到任何错误码，返回基础编号 + 1
        if (maxCode == 0) {
            return ERROR_CODE_BASE + 1;
        }

        return ERROR_CODE_BASE + maxCode + 1;
    }

    /**
     * 获取错误消息
     */
    private String getErrorMessage(String errorCodeName) {
        return ERROR_MESSAGES.getOrDefault(errorCodeName,
                "代码生成错误：" + errorCodeName.toLowerCase().replace("_", " "));
    }

    /**
     * 备份文件
     */
    private void backupFile(String filePath) {
        try {
            String backupPath = filePath + ".bak." + System.currentTimeMillis();
            FileUtil.copy(filePath, backupPath, true);
            log.info("[backupFile][已备份 ErrorCodeConstants.java 到: {}]", backupPath);
        } catch (Exception e) {
            log.warn("[backupFile][备份失败]", e);
        }
    }
}

