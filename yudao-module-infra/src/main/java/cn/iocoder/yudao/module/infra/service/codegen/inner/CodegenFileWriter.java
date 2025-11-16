package cn.iocoder.yudao.module.infra.service.codegen.inner;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.CodegenCheckConflictRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.CodegenWriteReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.CodegenWriteRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 代码生成文件写入器
 * 负责将生成的代码写入到项目目录
 *
 * @author AI Assistant
 */
@Component
@Slf4j
public class CodegenFileWriter {

    /**
     * 备份开关配置键
     */
    private static final String CONFIG_KEY_BACKUP_ENABLED = "codegen.backup.enabled";

    /**
     * 备份目录配置键
     */
    private static final String CONFIG_KEY_BACKUP_DIR = "codegen.backup.dir";

    @Resource
    private ConfigService configService;

    @Resource
    private CodegenPathResolver pathResolver;

    /**
     * 检查文件冲突
     *
     * @param codes 生成的代码 Map，key 为文件路径，value 为文件内容
     * @return 冲突检查结果
     */
    public CodegenCheckConflictRespVO checkConflicts(Map<String, String> codes) {
        List<CodegenCheckConflictRespVO.ConflictFile> conflictFiles = new ArrayList<>();

        for (Map.Entry<String, String> entry : codes.entrySet()) {
            String relativePath = entry.getKey();
            String newContent = entry.getValue();

            // 跳过SQL文件
            if (pathResolver.isSqlFile(relativePath)) {
                continue;
            }

            // 解析完整路径
            String fullPath = resolveFullPath(relativePath);
            File file = new File(fullPath);

            // 检查文件是否存在
            if (file.exists()) {
                try {
                    // 读取现有文件内容
                    String existingContent = FileUtil.readString(file, StandardCharsets.UTF_8);
                    boolean contentSame = existingContent.equals(newContent);

                    // 获取文件属性
                    BasicFileAttributes attrs = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    conflictFiles.add(CodegenCheckConflictRespVO.ConflictFile.builder()
                            .filePath(relativePath)
                            .fileSize(file.length())
                            .lastModified(sdf.format(new Date(attrs.lastModifiedTime().toMillis())))
                            .contentSame(contentSame)
                            .build());
                } catch (Exception e) {
                    log.error("[checkConflicts][检查文件冲突失败，文件路径：{}]", fullPath, e);
                }
            }
        }

        return CodegenCheckConflictRespVO.builder()
                .hasConflict(!conflictFiles.isEmpty())
                .conflictCount(conflictFiles.size())
                .conflictFiles(conflictFiles)
                .build();
    }

    /**
     * 写入文件
     *
     * @param codes           生成的代码 Map，key 为文件路径，value 为文件内容
     * @param conflictStrategy 冲突处理策略
     * @return 写入结果
     */
    public CodegenWriteRespVO writeFiles(Map<String, String> codes, Integer conflictStrategy) {
        List<CodegenWriteRespVO.ConflictFile> conflictFiles = new ArrayList<>();
        List<String> successFiles = new ArrayList<>();
        List<CodegenWriteRespVO.FailFile> failFiles = new ArrayList<>();

        for (Map.Entry<String, String> entry : codes.entrySet()) {
            String relativePath = entry.getKey();
            String content = entry.getValue();

            // 跳过SQL文件（SQL文件单独处理）
            if (pathResolver.isSqlFile(relativePath)) {
                continue;
            }

            try {
                // 解析完整路径
                String fullPath = resolveFullPath(relativePath);
                File file = new File(fullPath);

                // 检查文件是否存在
                if (file.exists()) {
                    // 处理冲突
                    boolean shouldWrite = handleConflict(file, conflictStrategy, conflictFiles, relativePath);
                    if (!shouldWrite) {
                        continue;
                    }
                }

                // 创建父目录
                FileUtil.mkParentDirs(file);

                // 写入文件
                FileUtil.writeString(content, file, StandardCharsets.UTF_8);
                successFiles.add(relativePath);
                log.info("[writeFiles][成功写入文件：{}]", fullPath);

            } catch (Exception e) {
                log.error("[writeFiles][写入文件失败，文件路径：{}]", relativePath, e);
                failFiles.add(CodegenWriteRespVO.FailFile.builder()
                        .filePath(relativePath)
                        .reason(e.getMessage())
                        .build());
            }
        }

        return CodegenWriteRespVO.builder()
                .successCount(successFiles.size())
                .skipCount(conflictFiles.size())
                .failCount(failFiles.size())
                .conflictFiles(conflictFiles)
                .successFiles(successFiles)
                .failFiles(failFiles)
                .build();
    }

    /**
     * 处理文件冲突
     *
     * @param file             文件
     * @param conflictStrategy 冲突处理策略
     * @param conflictFiles    冲突文件列表
     * @param relativePath     相对路径
     * @return 是否应该写入文件
     */
    private boolean handleConflict(File file, Integer conflictStrategy,
                                    List<CodegenWriteRespVO.ConflictFile> conflictFiles,
                                    String relativePath) {
        // 策略1：跳过
        if (CodegenWriteReqVO.ConflictStrategy.SKIP == conflictStrategy) {
            addConflictFile(file, conflictFiles, relativePath);
            return false;
        }

        // 策略2：直接覆盖
        if (CodegenWriteReqVO.ConflictStrategy.OVERWRITE == conflictStrategy) {
            return true;
        }

        // 策略3：备份后覆盖
        if (CodegenWriteReqVO.ConflictStrategy.BACKUP_AND_OVERWRITE == conflictStrategy) {
            backupFile(file);
            return true;
        }

        return false;
    }

    /**
     * 添加冲突文件到列表
     *
     * @param file          文件
     * @param conflictFiles 冲突文件列表
     * @param relativePath  相对路径
     */
    private void addConflictFile(File file, List<CodegenWriteRespVO.ConflictFile> conflictFiles, String relativePath) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            conflictFiles.add(CodegenWriteRespVO.ConflictFile.builder()
                    .filePath(relativePath)
                    .fileSize(file.length())
                    .lastModified(sdf.format(new Date(attrs.lastModifiedTime().toMillis())))
                    .build());
        } catch (Exception e) {
            log.error("[addConflictFile][添加冲突文件失败，文件路径：{}]", relativePath, e);
        }
    }

    /**
     * 备份文件
     *
     * @param file 文件
     */
    private void backupFile(File file) {
        // 检查是否启用备份
        ConfigDO backupEnabledConfig = configService.getConfigByKey(CONFIG_KEY_BACKUP_ENABLED);
        String backupEnabled = backupEnabledConfig != null ? backupEnabledConfig.getValue() : null;
        if (!"true".equalsIgnoreCase(backupEnabled)) {
            log.info("[backupFile][备份功能未启用，跳过备份]");
            return;
        }

        try {
            // 获取备份目录
            String backupDir = getBackupDir();

            // 生成备份文件名：原文件名.bak.yyyyMMdd_HHmmss
            String timestamp = DateUtil.format(new Date(), "yyyyMMdd_HHmmss");
            String backupFileName = file.getName() + ".bak." + timestamp;

            // 创建备份文件
            File backupFile = new File(backupDir, backupFileName);
            FileUtil.mkParentDirs(backupFile);
            FileUtil.copy(file, backupFile, true);

            log.info("[backupFile][成功备份文件：{} -> {}]", file.getAbsolutePath(), backupFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("[backupFile][备份文件失败，文件路径：{}]", file.getAbsolutePath(), e);
        }
    }

    /**
     * 获取备份目录
     *
     * @return 备份目录
     */
    private String getBackupDir() {
        ConfigDO backupDirConfig = configService.getConfigByKey(CONFIG_KEY_BACKUP_DIR);
        String backupDir = backupDirConfig != null ? backupDirConfig.getValue() : null;
        if (StrUtil.isBlank(backupDir)) {
            // 使用系统临时目录
            backupDir = System.getProperty("java.io.tmpdir") + File.separator + ".yudao" + File.separator + "codegen" + File.separator + "backup";
        }
        return backupDir;
    }

    /**
     * 解析完整路径
     *
     * @param relativePath 相对路径
     * @return 完整路径
     */
    private String resolveFullPath(String relativePath) {
        if (pathResolver.isBackendFile(relativePath)) {
            return pathResolver.resolveBackendFilePath(relativePath);
        } else if (pathResolver.isFrontendFile(relativePath)) {
            return pathResolver.resolveFrontendFilePath(relativePath);
        } else {
            throw new IllegalArgumentException("无法识别的文件类型：" + relativePath);
        }
    }

}

