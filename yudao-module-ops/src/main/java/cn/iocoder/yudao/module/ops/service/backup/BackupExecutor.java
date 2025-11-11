package cn.iocoder.yudao.module.ops.service.backup;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.infra.framework.file.core.client.FileClient;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupRecordDO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
import cn.iocoder.yudao.module.ops.dal.mysql.backup.BackupRecordMapper;
import cn.iocoder.yudao.module.ops.enums.backup.BackupGranularityEnum;
import cn.iocoder.yudao.module.ops.enums.backup.BackupStatusEnum;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClient;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupOptions;
import cn.iocoder.yudao.module.ops.framework.database.core.model.BackupResult;
import cn.iocoder.yudao.module.ops.service.datasource.OpsDataSourceConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 备份执行器
 * <p>
 * 负责执行数据库备份任务
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class BackupExecutor {

    @Resource
    private OpsDataSourceConfigService dataSourceConfigService;

    @Resource
    private BackupRecordMapper backupRecordMapper;

    @Resource
    private FileConfigService fileConfigService;

    /**
     * 执行备份任务
     *
     * @param task 备份任务
     * @return 备份记录 ID
     */
    public Long executeBackup(BackupTaskDO task) {
        log.info("[executeBackup][开始执行备份任务，任务ID：{}，任务名称：{}]", task.getId(), task.getName());

        // 创建备份记录
        BackupRecordDO record = createBackupRecord(task);

        try {
            // 获取数据源配置
            OpsDataSourceConfigDO dataSourceConfig = dataSourceConfigService.getDataSourceConfig(task.getDatasourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在");
            }

            // 获取数据库客户端
            DatabaseClient client = dataSourceConfigService.getDatabaseClient(task.getDatasourceId());

            // 构建备份选项
            BackupOptions options = buildBackupOptions(task);

            // 执行备份
            BackupResult result = client.backup(options);

            // 生成文件名
            String filename = generateFilename(task, dataSourceConfig, result);

            // 上传备份文件到文件存储
            String filePath = uploadBackupFile(task.getFileConfigId(), filename, result.getContent());

            // 更新备份记录为成功
            updateBackupRecordSuccess(record, filePath, result);

            log.info("[executeBackup][备份任务执行成功，任务ID：{}，文件路径：{}]", task.getId(), filePath);
            return record.getId();

        } catch (Exception e) {
            log.error("[executeBackup][备份任务执行失败，任务ID：{}]", task.getId(), e);
            // 更新备份记录为失败
            updateBackupRecordFailed(record, e.getMessage());
            throw new RuntimeException("备份任务执行失败：" + e.getMessage(), e);
        }
    }

    /**
     * 创建备份记录
     *
     * @param task 备份任务
     * @return 备份记录
     */
    private BackupRecordDO createBackupRecord(BackupTaskDO task) {
        BackupRecordDO record = new BackupRecordDO();
        record.setTaskId(task.getId());
        record.setDatasourceId(task.getDatasourceId());
        record.setBackupType(task.getBackupType());
        record.setBackupGranularity(task.getBackupGranularity());
        record.setBackupStatus(BackupStatusEnum.RUNNING.getStatus());
        record.setStartTime(LocalDateTime.now());
        backupRecordMapper.insert(record);
        return record;
    }

    /**
     * 构建备份选项
     *
     * @param task 备份任务
     * @return 备份选项
     */
    private BackupOptions buildBackupOptions(BackupTaskDO task) {
        BackupOptions options = new BackupOptions();
        options.setGranularity(task.getBackupGranularity());
        options.setCompress(true); // 默认压缩

        // 解析备份范围
        if (StrUtil.isNotBlank(task.getBackupScope())) {
            Map<String, Object> scope = JsonUtils.parseObject(task.getBackupScope(), Map.class);
            if (scope != null) {
                // 数据库列表
                if (scope.containsKey("databases")) {
                    options.setDatabases((List<String>) scope.get("databases"));
                }
                // 表列表
                if (scope.containsKey("tables")) {
                    options.setTables((Map<String, List<String>>) scope.get("tables"));
                }
                // 排除数据库列表
                if (scope.containsKey("excludeDatabases")) {
                    options.setExcludeDatabases((List<String>) scope.get("excludeDatabases"));
                }
                // 排除表列表
                if (scope.containsKey("excludeTables")) {
                    options.setExcludeTables((Map<String, List<String>>) scope.get("excludeTables"));
                }
            }
        }

        return options;
    }

    /**
     * 生成备份文件名
     *
     * @param task             备份任务
     * @param dataSourceConfig 数据源配置
     * @param result           备份结果
     * @return 文件名
     */
    private String generateFilename(BackupTaskDO task, OpsDataSourceConfigDO dataSourceConfig, BackupResult result) {
        String pattern = task.getFilenamePattern();
        if (StrUtil.isBlank(pattern)) {
            pattern = "{datasource}_{datetime}{ext}";
        }

        // 移除用户模板中的文件扩展名（如 .zip, .sql, .gz 等）
        // 因为实际扩展名由 result.getFileExtension() 决定
        pattern = removeFileExtension(pattern);

        // 替换占位符
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{datasource}", dataSourceConfig.getName());
        placeholders.put("{date}", DateUtil.format(LocalDateTime.now(), "yyyyMMdd"));
        placeholders.put("{time}", DateUtil.format(LocalDateTime.now(), "HHmmss"));
        placeholders.put("{datetime}", DateUtil.format(LocalDateTime.now(), "yyyyMMdd_HHmmss"));
        placeholders.put("{timestamp}", String.valueOf(System.currentTimeMillis()));
        placeholders.put("{type}", BackupGranularityEnum.getByGranularity(task.getBackupGranularity()).name().toLowerCase());
        placeholders.put("{ext}", result.getFileExtension());

        // 如果有数据库信息，添加数据库占位符
        if (result.getBackupInfo() != null && result.getBackupInfo().containsKey("databases")) {
            List<String> databases = (List<String>) result.getBackupInfo().get("databases");
            if (databases != null && !databases.isEmpty()) {
                placeholders.put("{database}", databases.get(0));
            }
        }

        String filename = pattern;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            filename = filename.replace(entry.getKey(), entry.getValue());
        }

        return filename;
    }

    /**
     * 移除文件名模板中的扩展名
     * <p>
     * 例如：backup_{datasource}_{datetime}.zip -> backup_{datasource}_{datetime}
     *
     * @param pattern 文件名模板
     * @return 移除扩展名后的模板
     */
    private String removeFileExtension(String pattern) {
        // 常见的压缩文件扩展名
        String[] extensions = {".zip", ".gz", ".tar.gz", ".tar", ".bz2", ".7z", ".sql", ".sql.gz"};

        for (String ext : extensions) {
            if (pattern.endsWith(ext)) {
                return pattern.substring(0, pattern.length() - ext.length());
            }
        }

        return pattern;
    }

    /**
     * 上传备份文件到文件存储
     *
     * @param fileConfigId 文件存储配置 ID
     * @param filename     文件名
     * @param content      文件内容
     * @return 文件 URL
     */
    private String uploadBackupFile(Long fileConfigId, String filename, byte[] content) {
        try {
            // 获取指定的文件客户端
            FileClient fileClient = fileConfigService.getFileClient(fileConfigId);
            Assert.notNull(fileClient, "文件客户端不能为空，fileConfigId: " + fileConfigId);

            // 生成文件路径（包含 backup 目录和日期子目录）
            String directory = "backup/" + DateUtil.format(LocalDateTime.now(), "yyyyMMdd");
            String path = directory + "/" + filename;

            // 上传文件
            String url = fileClient.upload(content, path, "application/octet-stream");
            log.info("[uploadBackupFile][文件上传成功，文件名：{}，路径：{}，URL：{}]", filename, path, url);

            return url;
        } catch (Exception e) {
            log.error("[uploadBackupFile][文件上传失败，文件名：{}]", filename, e);
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 更新备份记录为成功
     *
     * @param record   备份记录
     * @param filePath 文件路径
     * @param result   备份结果
     */
    private void updateBackupRecordSuccess(BackupRecordDO record, String filePath, BackupResult result) {
        record.setBackupStatus(BackupStatusEnum.SUCCESS.getStatus());
        record.setFilePath(filePath);
        record.setFileSize(result.getFileSize());
        record.setEndTime(LocalDateTime.now());
        record.setDuration((int) ChronoUnit.SECONDS.between(record.getStartTime(), record.getEndTime()));
        record.setBackupInfo(JsonUtils.toJsonString(result.getBackupInfo()));
        backupRecordMapper.updateById(record);
    }

    /**
     * 更新备份记录为失败
     *
     * @param record       备份记录
     * @param errorMessage 错误信息
     */
    private void updateBackupRecordFailed(BackupRecordDO record, String errorMessage) {
        record.setBackupStatus(BackupStatusEnum.FAILED.getStatus());
        record.setEndTime(LocalDateTime.now());
        record.setDuration((int) ChronoUnit.SECONDS.between(record.getStartTime(), record.getEndTime()));
        record.setErrorMessage(errorMessage);
        backupRecordMapper.updateById(record);
    }

}

