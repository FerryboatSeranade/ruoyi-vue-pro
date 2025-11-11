package cn.iocoder.yudao.module.ops.dal.mysql.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task.BackupTaskPageReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.backup.BackupTaskDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 备份任务 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface BackupTaskMapper extends BaseMapperX<BackupTaskDO> {

    /**
     * 根据数据源 ID 查询备份任务列表
     *
     * @param datasourceId 数据源 ID
     * @return 备份任务列表
     */
    default List<BackupTaskDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(BackupTaskDO::getDatasourceId, datasourceId);
    }

    /**
     * 查询所有启用的备份任务
     *
     * @return 备份任务列表
     */
    default List<BackupTaskDO> selectListByStatus(Integer status) {
        return selectList(BackupTaskDO::getStatus, status);
    }

    /**
     * 分页查询备份任务
     *
     * @param reqVO 分页查询条件
     * @return 分页结果
     */
    default PageResult<BackupTaskDO> selectPage(BackupTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BackupTaskDO>()
                .likeIfPresent(BackupTaskDO::getName, reqVO.getName())
                .eqIfPresent(BackupTaskDO::getDatasourceId, reqVO.getDatasourceId())
                .eqIfPresent(BackupTaskDO::getBackupType, reqVO.getBackupType())
                .eqIfPresent(BackupTaskDO::getBackupGranularity, reqVO.getBackupGranularity())
                .eqIfPresent(BackupTaskDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BackupTaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BackupTaskDO::getId));
    }

}

