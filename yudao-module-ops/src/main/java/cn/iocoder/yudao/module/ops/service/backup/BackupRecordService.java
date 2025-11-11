package cn.iocoder.yudao.module.ops.service.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record.BackupRecordPageReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupRecordDO;

import java.util.List;

/**
 * 备份记录 Service 接口
 *
 * @author 芋道源码
 */
public interface BackupRecordService {

    /**
     * 删除备份记录
     *
     * @param id 编号
     */
    void deleteBackupRecord(Long id);

    /**
     * 获得备份记录
     *
     * @param id 编号
     * @return 备份记录
     */
    BackupRecordDO getBackupRecord(Long id);

    /**
     * 获得备份记录列表
     *
     * @param taskId 任务 ID
     * @return 备份记录列表
     */
    List<BackupRecordDO> getBackupRecordListByTaskId(Long taskId);

    /**
     * 获得备份记录分页
     *
     * @param pageReqVO 分页查询
     * @return 备份记录分页
     */
    PageResult<BackupRecordDO> getBackupRecordPage(BackupRecordPageReqVO pageReqVO);

    /**
     * 清理过期备份记录
     *
     * @param retentionDays 保留天数
     * @return 清理数量
     */
    int cleanExpiredBackupRecords(Integer retentionDays);

}

