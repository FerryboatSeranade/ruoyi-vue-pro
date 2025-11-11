package cn.iocoder.yudao.module.ops.job;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import cn.iocoder.yudao.module.ops.service.backup.BackupExecutor;
import cn.iocoder.yudao.module.ops.service.backup.BackupRecordService;
import cn.iocoder.yudao.module.ops.service.backup.BackupTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据库备份定时任务
 * <p>
 * 定时执行所有启用的备份任务
 *
 * @author 芋道源码
 */
@Component
@Slf4j
public class DatabaseBackupJob implements JobHandler {

    @Resource
    private BackupTaskService backupTaskService;

    @Resource
    private BackupExecutor backupExecutor;

    @Resource
    private BackupRecordService backupRecordService;

    @Override
    @TenantJob // 标记多租户
    public String execute(String param) {
        log.info("[execute][开始执行数据库备份定时任务]");

        // 获取所有启用的备份任务
        List<BackupTaskDO> tasks = backupTaskService.getBackupTaskList();
        if (tasks == null || tasks.isEmpty()) {
            log.info("[execute][没有启用的备份任务]");
            return "没有启用的备份任务";
        }

        // 执行备份任务
        int successCount = 0;
        int failCount = 0;
        for (BackupTaskDO task : tasks) {
            // 只执行启用的任务
            if (task.getStatus() == null || task.getStatus() != 1) {
                continue;
            }

            try {
                log.info("[execute][开始执行备份任务，任务ID：{}，任务名称：{}]", task.getId(), task.getName());
                backupExecutor.executeBackup(task);
                successCount++;
                log.info("[execute][备份任务执行成功，任务ID：{}]", task.getId());
            } catch (Exception e) {
                failCount++;
                log.error("[execute][备份任务执行失败，任务ID：{}]", task.getId(), e);
            }
        }

        // 清理过期备份记录
        int cleanCount = 0;
        for (BackupTaskDO task : tasks) {
            if (task.getRetentionDays() != null && task.getRetentionDays() > 0) {
                try {
                    int count = backupRecordService.cleanExpiredBackupRecords(task.getRetentionDays());
                    cleanCount += count;
                } catch (Exception e) {
                    log.error("[execute][清理过期备份记录失败，任务ID：{}]", task.getId(), e);
                }
            }
        }

        String result = StrUtil.format("执行备份任务 {} 个（成功 {} 个，失败 {} 个），清理过期备份 {} 个",
                successCount + failCount, successCount, failCount, cleanCount);
        log.info("[execute][数据库备份定时任务执行完成：{}]", result);
        return result;
    }

}

