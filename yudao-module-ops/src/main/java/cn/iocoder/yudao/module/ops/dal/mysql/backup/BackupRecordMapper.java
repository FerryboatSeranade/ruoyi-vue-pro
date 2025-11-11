package cn.iocoder.yudao.module.ops.dal.mysql.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record.BackupRecordPageReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 备份记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface BackupRecordMapper extends BaseMapperX<BackupRecordDO> {

    /**
     * 根据任务 ID 查询备份记录列表
     *
     * @param taskId 任务 ID
     * @return 备份记录列表
     */
    default List<BackupRecordDO> selectListByTaskId(Long taskId) {
        return selectList(BackupRecordDO::getTaskId, taskId);
    }

    /**
     * 根据数据源 ID 查询备份记录列表
     *
     * @param datasourceId 数据源 ID
     * @return 备份记录列表
     */
    default List<BackupRecordDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(BackupRecordDO::getDatasourceId, datasourceId);
    }

    /**
     * 查询指定时间之前的备份记录
     *
     * @param beforeTime 时间
     * @return 备份记录列表
     */
    default List<BackupRecordDO> selectListBeforeTime(LocalDateTime beforeTime) {
        return selectList(new LambdaQueryWrapperX<BackupRecordDO>()
                .lt(BackupRecordDO::getCreateTime, beforeTime));
    }

    /**
     * 分页查询备份记录
     *
     * @param reqVO 分页查询条件
     * @return 分页结果
     */
    default PageResult<BackupRecordDO> selectPage(BackupRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BackupRecordDO>()
                .eqIfPresent(BackupRecordDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(BackupRecordDO::getDatasourceId, reqVO.getDatasourceId())
                .eqIfPresent(BackupRecordDO::getBackupStatus, reqVO.getBackupStatus())
                .betweenIfPresent(BackupRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BackupRecordDO::getId));
    }

}

