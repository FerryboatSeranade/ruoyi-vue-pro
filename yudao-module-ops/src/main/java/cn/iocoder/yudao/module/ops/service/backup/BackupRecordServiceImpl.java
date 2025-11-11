package cn.iocoder.yudao.module.ops.service.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record.BackupRecordPageReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupRecordDO;
import cn.iocoder.yudao.module.ops.dal.mysql.backup.BackupRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ops.enums.ErrorCodeConstants.BACKUP_RECORD_NOT_EXISTS;

/**
 * 备份记录 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class BackupRecordServiceImpl implements BackupRecordService {

    @Resource
    private BackupRecordMapper backupRecordMapper;

    @Override
    public void deleteBackupRecord(Long id) {
        // 校验存在
        validateBackupRecordExists(id);

        // 删除
        backupRecordMapper.deleteById(id);
    }

    @Override
    public BackupRecordDO getBackupRecord(Long id) {
        return backupRecordMapper.selectById(id);
    }

    @Override
    public List<BackupRecordDO> getBackupRecordListByTaskId(Long taskId) {
        return backupRecordMapper.selectListByTaskId(taskId);
    }

    @Override
    public PageResult<BackupRecordDO> getBackupRecordPage(BackupRecordPageReqVO pageReqVO) {
        return backupRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public int cleanExpiredBackupRecords(Integer retentionDays) {
        if (retentionDays == null || retentionDays <= 0) {
            return 0;
        }

        // 计算过期时间
        LocalDateTime expireTime = LocalDateTime.now().minusDays(retentionDays);

        // 查询过期记录
        List<BackupRecordDO> expiredRecords = backupRecordMapper.selectListBeforeTime(expireTime);

        // 删除过期记录
        int count = 0;
        for (BackupRecordDO record : expiredRecords) {
            // TODO: 删除备份文件
            backupRecordMapper.deleteById(record.getId());
            count++;
        }

        log.info("[cleanExpiredBackupRecords][清理过期备份记录成功，清理数量：{}]", count);
        return count;
    }

    /**
     * 校验备份记录是否存在
     *
     * @param id 编号
     */
    private void validateBackupRecordExists(Long id) {
        if (backupRecordMapper.selectById(id) == null) {
            throw exception(BACKUP_RECORD_NOT_EXISTS);
        }
    }

}

