package cn.iocoder.yudao.module.ops.service.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import cn.iocoder.yudao.module.ops.dal.mysql.backup.BackupTaskMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ops.enums.ErrorCodeConstants.*;

/**
 * 备份任务 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class BackupTaskServiceImpl implements BackupTaskService {

    @Resource
    private BackupTaskMapper backupTaskMapper;

    @Resource
    private BackupExecutor backupExecutor;

    @Override
    public Long createBackupTask(BackupTaskSaveReqVO createReqVO) {
        // 插入数据库
        BackupTaskDO backupTask = BeanUtils.toBean(createReqVO, BackupTaskDO.class);
        backupTaskMapper.insert(backupTask);

        // 返回
        return backupTask.getId();
    }

    @Override
    public void updateBackupTask(BackupTaskSaveReqVO updateReqVO) {
        // 校验存在
        validateBackupTaskExists(updateReqVO.getId());

        // 更新数据库
        BackupTaskDO updateObj = BeanUtils.toBean(updateReqVO, BackupTaskDO.class);
        backupTaskMapper.updateById(updateObj);
    }

    @Override
    public void deleteBackupTask(Long id) {
        // 校验存在
        validateBackupTaskExists(id);

        // 删除
        backupTaskMapper.deleteById(id);
    }

    @Override
    public BackupTaskDO getBackupTask(Long id) {
        return backupTaskMapper.selectById(id);
    }

    @Override
    public List<BackupTaskDO> getBackupTaskList() {
        return backupTaskMapper.selectList();
    }

    @Override
    public PageResult<BackupTaskDO> getBackupTaskPage(BackupTaskPageReqVO pageReqVO) {
        return backupTaskMapper.selectPage(pageReqVO);
    }

    @Override
    public Long executeBackupTask(Long id) {
        // 校验存在
        BackupTaskDO task = validateBackupTaskExists(id);

        // 执行备份
        return backupExecutor.executeBackup(task);
    }

    @Override
    public void startBackupTask(Long id) {
        // 校验存在
        BackupTaskDO task = validateBackupTaskExists(id);

        // 更新状态为运行
        BackupTaskDO updateObj = new BackupTaskDO();
        updateObj.setId(id);
        updateObj.setStatus(1); // 运行
        backupTaskMapper.updateById(updateObj);

        log.info("[startBackupTask][启动备份任务成功，任务ID：{}]", id);
    }

    @Override
    public void stopBackupTask(Long id) {
        // 校验存在
        BackupTaskDO task = validateBackupTaskExists(id);

        // 更新状态为停止
        BackupTaskDO updateObj = new BackupTaskDO();
        updateObj.setId(id);
        updateObj.setStatus(0); // 停止
        backupTaskMapper.updateById(updateObj);

        log.info("[stopBackupTask][停止备份任务成功，任务ID：{}]", id);
    }

    /**
     * 校验备份任务是否存在
     *
     * @param id 编号
     * @return 备份任务
     */
    private BackupTaskDO validateBackupTaskExists(Long id) {
        BackupTaskDO task = backupTaskMapper.selectById(id);
        if (task == null) {
            throw exception(BACKUP_TASK_NOT_EXISTS);
        }
        return task;
    }

}

