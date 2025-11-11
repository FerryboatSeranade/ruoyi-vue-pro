package cn.iocoder.yudao.module.ops.controller.admin.backup;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskRespVO;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import cn.iocoder.yudao.module.ops.service.backup.BackupTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 备份任务 Controller
 *
 * @author 芋道源码
 */
@Tag(name = "管理后台 - 备份任务")
@RestController
@RequestMapping("/ops/backup-task")
@Validated
public class BackupTaskController {

    @Resource
    private BackupTaskService backupTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建备份任务")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:create')")
    public CommonResult<Long> createBackupTask(@Valid @RequestBody BackupTaskSaveReqVO createReqVO) {
        return success(backupTaskService.createBackupTask(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新备份任务")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:update')")
    public CommonResult<Boolean> updateBackupTask(@Valid @RequestBody BackupTaskSaveReqVO updateReqVO) {
        backupTaskService.updateBackupTask(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除备份任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ops:backup-task:delete')")
    public CommonResult<Boolean> deleteBackupTask(@RequestParam("id") Long id) {
        backupTaskService.deleteBackupTask(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得备份任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:query')")
    public CommonResult<BackupTaskRespVO> getBackupTask(@RequestParam("id") Long id) {
        BackupTaskDO backupTask = backupTaskService.getBackupTask(id);
        return success(BeanUtils.toBean(backupTask, BackupTaskRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得备份任务列表")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:query')")
    public CommonResult<List<BackupTaskRespVO>> getBackupTaskList() {
        List<BackupTaskDO> list = backupTaskService.getBackupTaskList();
        return success(BeanUtils.toBean(list, BackupTaskRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得备份任务分页")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:query')")
    public CommonResult<PageResult<BackupTaskRespVO>> getBackupTaskPage(@Valid BackupTaskPageReqVO pageReqVO) {
        PageResult<BackupTaskDO> pageResult = backupTaskService.getBackupTaskPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BackupTaskRespVO.class));
    }

    @PostMapping("/execute")
    @Operation(summary = "手动执行备份任务")
    @Parameter(name = "id", description = "任务 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:execute')")
    public CommonResult<Long> executeBackupTask(@RequestParam("id") Long id) {
        return success(backupTaskService.executeBackupTask(id));
    }

    @PutMapping("/start")
    @Operation(summary = "启动备份任务")
    @Parameter(name = "id", description = "任务 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:update')")
    public CommonResult<Boolean> startBackupTask(@RequestParam("id") Long id) {
        backupTaskService.startBackupTask(id);
        return success(true);
    }

    @PutMapping("/stop")
    @Operation(summary = "停止备份任务")
    @Parameter(name = "id", description = "任务 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-task:update')")
    public CommonResult<Boolean> stopBackupTask(@RequestParam("id") Long id) {
        backupTaskService.stopBackupTask(id);
        return success(true);
    }

}

