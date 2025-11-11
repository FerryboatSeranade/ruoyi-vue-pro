package cn.iocoder.yudao.module.ops.service.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 备份任务 Service 接口
 *
 * @author 芋道源码
 */
public interface BackupTaskService {

    /**
     * 创建备份任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createBackupTask(@Valid BackupTaskSaveReqVO createReqVO);

    /**
     * 更新备份任务
     *
     * @param updateReqVO 更新信息
     */
    void updateBackupTask(@Valid BackupTaskSaveReqVO updateReqVO);

    /**
     * 删除备份任务
     *
     * @param id 编号
     */
    void deleteBackupTask(Long id);

    /**
     * 获得备份任务
     *
     * @param id 编号
     * @return 备份任务
     */
    BackupTaskDO getBackupTask(Long id);

    /**
     * 获得备份任务列表
     *
     * @return 备份任务列表
     */
    List<BackupTaskDO> getBackupTaskList();

    /**
     * 获得备份任务分页
     *
     * @param pageReqVO 分页查询
     * @return 备份任务分页
     */
    PageResult<BackupTaskDO> getBackupTaskPage(BackupTaskPageReqVO pageReqVO);

    /**
     * 手动执行备份任务
     *
     * @param id 任务 ID
     * @return 备份记录 ID
     */
    Long executeBackupTask(Long id);

    /**
     * 启动备份任务
     *
     * @param id 任务 ID
     */
    void startBackupTask(Long id);

    /**
     * 停止备份任务
     *
     * @param id 任务 ID
     */
    void stopBackupTask(Long id);

}

