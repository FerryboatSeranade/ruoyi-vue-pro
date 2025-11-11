package cn.iocoder.yudao.module.ops.dal.mysql.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigPageReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Ops 数据源配置 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface OpsDataSourceConfigMapper extends BaseMapperX<OpsDataSourceConfigDO> {

    /**
     * 根据名称查询数据源配置
     *
     * @param name 数据源名称
     * @return 数据源配置
     */
    default OpsDataSourceConfigDO selectByName(String name) {
        return selectOne(OpsDataSourceConfigDO::getName, name);
    }

    /**
     * 分页查询数据源配置
     *
     * @param reqVO 分页查询条件
     * @return 分页结果
     */
    default PageResult<OpsDataSourceConfigDO> selectPage(DataSourceConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OpsDataSourceConfigDO>()
                .likeIfPresent(OpsDataSourceConfigDO::getName, reqVO.getName())
                .eqIfPresent(OpsDataSourceConfigDO::getDbType, reqVO.getDbType())
                .eqIfPresent(OpsDataSourceConfigDO::getConnectionType, reqVO.getConnectionType())
                .eqIfPresent(OpsDataSourceConfigDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(OpsDataSourceConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(OpsDataSourceConfigDO::getId));
    }

}

