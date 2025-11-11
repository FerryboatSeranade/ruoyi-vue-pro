package cn.iocoder.yudao.module.ops.service.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClient;
import jakarta.validation.Valid;

import java.util.List;

/**
 * Ops 数据源配置 Service 接口
 *
 * @author 芋道源码
 */
public interface OpsDataSourceConfigService {

    /**
     * 创建数据源配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDataSourceConfig(@Valid DataSourceConfigSaveReqVO createReqVO);

    /**
     * 更新数据源配置
     *
     * @param updateReqVO 更新信息
     */
    void updateDataSourceConfig(@Valid DataSourceConfigSaveReqVO updateReqVO);

    /**
     * 删除数据源配置
     *
     * @param id 编号
     */
    void deleteDataSourceConfig(Long id);

    /**
     * 获得数据源配置
     *
     * @param id 编号
     * @return 数据源配置
     */
    OpsDataSourceConfigDO getDataSourceConfig(Long id);

    /**
     * 获得数据源配置列表
     *
     * @return 数据源配置列表
     */
    List<OpsDataSourceConfigDO> getDataSourceConfigList();

    /**
     * 获得数据源配置分页
     *
     * @param pageReqVO 分页查询
     * @return 数据源配置分页
     */
    PageResult<OpsDataSourceConfigDO> getDataSourceConfigPage(DataSourceConfigPageReqVO pageReqVO);

    /**
     * 测试数据源连接
     *
     * @param id 编号
     * @return 是否连接成功
     */
    boolean testConnection(Long id);

    /**
     * 获取数据库客户端
     *
     * @param id 编号
     * @return 数据库客户端
     */
    DatabaseClient getDatabaseClient(Long id);

    /**
     * 获取数据库列表
     *
     * @param id 数据源配置 ID
     * @return 数据库列表
     */
    List<String> getDatabaseList(Long id);

    /**
     * 获取表列表
     *
     * @param id       数据源配置 ID
     * @param database 数据库名称
     * @return 表列表
     */
    List<String> getTableList(Long id, String database);

}

