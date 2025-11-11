package cn.iocoder.yudao.module.ops.controller.admin.backup;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record.BackupRecordPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record.BackupRecordRespVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupRecordDO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
import cn.iocoder.yudao.module.ops.service.backup.BackupRecordService;
import cn.iocoder.yudao.module.ops.service.backup.BackupTaskService;
import cn.iocoder.yudao.module.ops.service.datasource.OpsDataSourceConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 备份记录 Controller
 *
 * @author 芋道源码
 */
@Tag(name = "管理后台 - 备份记录")
@RestController
@RequestMapping("/ops/backup-record")
@Validated
public class BackupRecordController {

    @Resource
    private BackupRecordService backupRecordService;

    @Resource
    private BackupTaskService backupTaskService;

    @Resource
    private OpsDataSourceConfigService dataSourceConfigService;

    @DeleteMapping("/delete")
    @Operation(summary = "删除备份记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ops:backup-record:delete')")
    public CommonResult<Boolean> deleteBackupRecord(@RequestParam("id") Long id) {
        backupRecordService.deleteBackupRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得备份记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-record:query')")
    public CommonResult<BackupRecordRespVO> getBackupRecord(@RequestParam("id") Long id) {
        BackupRecordDO backupRecord = backupRecordService.getBackupRecord(id);
        BackupRecordRespVO respVO = BeanUtils.toBean(backupRecord, BackupRecordRespVO.class);
        fillTaskAndDatasourceName(respVO, backupRecord);
        return success(respVO);
    }

    @GetMapping("/list-by-task")
    @Operation(summary = "获得备份记录列表（按任务）")
    @Parameter(name = "taskId", description = "任务 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:backup-record:query')")
    public CommonResult<List<BackupRecordRespVO>> getBackupRecordListByTaskId(@RequestParam("taskId") Long taskId) {
        List<BackupRecordDO> list = backupRecordService.getBackupRecordListByTaskId(taskId);
        List<BackupRecordRespVO> respList = BeanUtils.toBean(list, BackupRecordRespVO.class);
        fillTaskAndDatasourceNames(respList, list);
        return success(respList);
    }

    @GetMapping("/page")
    @Operation(summary = "获得备份记录分页")
    @PreAuthorize("@ss.hasPermission('ops:backup-record:query')")
    public CommonResult<PageResult<BackupRecordRespVO>> getBackupRecordPage(@Valid BackupRecordPageReqVO pageReqVO) {
        PageResult<BackupRecordDO> pageResult = backupRecordService.getBackupRecordPage(pageReqVO);
        PageResult<BackupRecordRespVO> respPageResult = BeanUtils.toBean(pageResult, BackupRecordRespVO.class);
        fillTaskAndDatasourceNames(respPageResult.getList(), pageResult.getList());
        return success(respPageResult);
    }

    /**
     * 填充任务名称和数据源名称（单个记录）
     */
    private void fillTaskAndDatasourceName(BackupRecordRespVO respVO, BackupRecordDO record) {
        // 填充任务名称
        if (record.getTaskId() != null) {
            BackupTaskDO task = backupTaskService.getBackupTask(record.getTaskId());
            if (task != null) {
                respVO.setTaskName(task.getName());
            }
        }

        // 填充数据源名称
        if (record.getDatasourceId() != null) {
            OpsDataSourceConfigDO dataSource = dataSourceConfigService.getDataSourceConfig(record.getDatasourceId());
            if (dataSource != null) {
                respVO.setDatasourceName(dataSource.getName());
            }
        }
    }

    /**
     * 填充任务名称和数据源名称（批量）
     */
    private void fillTaskAndDatasourceNames(List<BackupRecordRespVO> respList, List<BackupRecordDO> recordList) {
        if (respList == null || respList.isEmpty()) {
            return;
        }

        // 批量查询任务
        List<Long> taskIds = recordList.stream()
                .map(BackupRecordDO::getTaskId)
                .distinct()
                .collect(Collectors.toList());

        // 逐个查询任务（因为 Service 没有批量查询方法）
        Map<Long, String> taskNameMap = taskIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            BackupTaskDO task = backupTaskService.getBackupTask(id);
                            return task != null ? task.getName() : null;
                        }
                ));

        // 批量查询数据源
        List<Long> datasourceIds = recordList.stream()
                .map(BackupRecordDO::getDatasourceId)
                .distinct()
                .collect(Collectors.toList());

        // 逐个查询数据源（因为 Service 没有批量查询方法）
        Map<Long, String> datasourceNameMap = datasourceIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            OpsDataSourceConfigDO dataSource = dataSourceConfigService.getDataSourceConfig(id);
                            return dataSource != null ? dataSource.getName() : null;
                        }
                ));

        // 填充名称
        for (int i = 0; i < respList.size(); i++) {
            BackupRecordRespVO respVO = respList.get(i);
            BackupRecordDO record = recordList.get(i);
            respVO.setTaskName(taskNameMap.get(record.getTaskId()));
            respVO.setDatasourceName(datasourceNameMap.get(record.getDatasourceId()));
        }
    }

}

