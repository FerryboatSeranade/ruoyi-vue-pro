package cn.iocoder.yudao.module.ops.service.datasource;

import cn.hutool.core.bean.BeanUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
import cn.iocoder.yudao.module.ops.dal.mysql.datasource.OpsDataSourceConfigMapper;
import cn.iocoder.yudao.module.ops.enums.datasource.DatabaseTypeEnum;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClient;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ops.enums.ErrorCodeConstants.*;

/**
 * Ops 数据源配置 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class OpsDataSourceConfigServiceImpl implements OpsDataSourceConfigService {

    @Resource
    private OpsDataSourceConfigMapper opsDataSourceConfigMapper;

    /**
     * 数据库客户端缓存
     * <p>
     * key: 数据源配置 ID
     * value: 数据库客户端
     */
    private final Map<Long, DatabaseClient> clientCache = new ConcurrentHashMap<>();

    @Override
    public Long createDataSourceConfig(DataSourceConfigSaveReqVO createReqVO) {
        // 校验数据源名称唯一
        validateDataSourceNameUnique(null, createReqVO.getName());

        log.info("[createDataSourceConfig][创建数据源，名称：{}，前端传入配置：{}]",
                createReqVO.getName(), JsonUtils.toJsonString(createReqVO.getConfig()));

        // 插入数据库
        OpsDataSourceConfigDO dataSourceConfig = new OpsDataSourceConfigDO();
        // 手动复制字段，排除 config
        dataSourceConfig.setName(createReqVO.getName());
        dataSourceConfig.setDbType(createReqVO.getDbType());
        dataSourceConfig.setConnectionType(createReqVO.getConnectionType());
        dataSourceConfig.setStatus(createReqVO.getStatus());
        dataSourceConfig.setRemark(createReqVO.getRemark());
        // 将 Map 转换为具体的 Config 对象
        DatabaseClientConfig parsedConfig = parseClientConfig(createReqVO.getDbType(), createReqVO.getConnectionType(), createReqVO.getConfig());
        log.info("[createDataSourceConfig][解析后的配置：{}]", JsonUtils.toJsonString(parsedConfig));
        dataSourceConfig.setConfig(parsedConfig);
        opsDataSourceConfigMapper.insert(dataSourceConfig);

        // 返回
        return dataSourceConfig.getId();
    }

    @Override
    public void updateDataSourceConfig(DataSourceConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateDataSourceConfigExists(updateReqVO.getId());
        // 校验数据源名称唯一
        validateDataSourceNameUnique(updateReqVO.getId(), updateReqVO.getName());

        log.info("[updateDataSourceConfig][更新数据源，ID：{}，名称：{}，前端传入配置：{}]",
                updateReqVO.getId(), updateReqVO.getName(), JsonUtils.toJsonString(updateReqVO.getConfig()));

        // 更新数据库
        OpsDataSourceConfigDO updateObj = new OpsDataSourceConfigDO();
        // 手动复制字段，排除 config
        updateObj.setId(updateReqVO.getId());
        updateObj.setName(updateReqVO.getName());
        updateObj.setDbType(updateReqVO.getDbType());
        updateObj.setConnectionType(updateReqVO.getConnectionType());
        updateObj.setStatus(updateReqVO.getStatus());
        updateObj.setRemark(updateReqVO.getRemark());
        // 将 Map 转换为具体的 Config 对象
        DatabaseClientConfig parsedConfig = parseClientConfig(updateReqVO.getDbType(), updateReqVO.getConnectionType(), updateReqVO.getConfig());
        log.info("[updateDataSourceConfig][解析后的配置：{}]", JsonUtils.toJsonString(parsedConfig));
        updateObj.setConfig(parsedConfig);
        opsDataSourceConfigMapper.updateById(updateObj);

        // 清除缓存
        clearCache(updateReqVO.getId());
    }

    @Override
    public void deleteDataSourceConfig(Long id) {
        // 校验存在
        validateDataSourceConfigExists(id);

        // 删除
        opsDataSourceConfigMapper.deleteById(id);

        // 清除缓存
        clearCache(id);
    }

    @Override
    public OpsDataSourceConfigDO getDataSourceConfig(Long id) {
        return opsDataSourceConfigMapper.selectById(id);
    }

    @Override
    public List<OpsDataSourceConfigDO> getDataSourceConfigList() {
        return opsDataSourceConfigMapper.selectList();
    }

    @Override
    public PageResult<OpsDataSourceConfigDO> getDataSourceConfigPage(DataSourceConfigPageReqVO pageReqVO) {
        return opsDataSourceConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public boolean testConnection(Long id) {
        DatabaseClient client = getDatabaseClient(id);
        boolean result = client.testConnection();
        if (!result) {
            throw exception(DATASOURCE_CONFIG_CONNECTION_FAILED);
        }
        return true;
    }

    @Override
    public DatabaseClient getDatabaseClient(Long id) {
        // 从缓存中获取
        DatabaseClient client = clientCache.get(id);
        if (client != null) {
            log.info("[getDatabaseClient][从缓存获取客户端，ID：{}]", id);
            return client;
        }

        // 从数据库中获取
        OpsDataSourceConfigDO config = getDataSourceConfig(id);
        if (config == null) {
            throw exception(DATASOURCE_CONFIG_NOT_EXISTS);
        }

        log.info("[getDatabaseClient][从数据库读取配置，ID：{}，名称：{}，配置：{}]",
                id, config.getName(), JsonUtils.toJsonString(config.getConfig()));

        // 创建客户端
        DatabaseClientFactory factory = new DatabaseClientFactory();
        client = factory.createDatabaseClient(id, config.getDbType(), config.getConfig());

        // 放入缓存
        clientCache.put(id, client);

        return client;
    }

    @Override
    public List<String> getDatabaseList(Long id) {
        DatabaseClient client = getDatabaseClient(id);
        return client.getDatabaseList();
    }

    @Override
    public List<String> getTableList(Long id, String database) {
        DatabaseClient client = getDatabaseClient(id);
        return client.getTableList(database);
    }

    /**
     * 校验数据源配置是否存在
     *
     * @param id 编号
     */
    private void validateDataSourceConfigExists(Long id) {
        if (opsDataSourceConfigMapper.selectById(id) == null) {
            throw exception(DATASOURCE_CONFIG_NOT_EXISTS);
        }
    }

    /**
     * 校验数据源名称唯一
     *
     * @param id   编号
     * @param name 名称
     */
    private void validateDataSourceNameUnique(Long id, String name) {
        OpsDataSourceConfigDO config = opsDataSourceConfigMapper.selectByName(name);
        if (config == null) {
            return;
        }
        // 如果 id 为空，说明是新增，只要存在就报错
        if (id == null) {
            throw exception(DATASOURCE_CONFIG_NAME_DUPLICATE);
        }
        // 如果 id 不为空，说明是修改，如果存在且 id 不同，则报错
        if (!config.getId().equals(id)) {
            throw exception(DATASOURCE_CONFIG_NAME_DUPLICATE);
        }
    }

    /**
     * 将 Map 转换为具体的 Config 对象
     *
     * @param dbType 数据库类型
     * @param connectionType 连接方式
     * @param config 配置 Map
     * @return Config 对象
     */
    private DatabaseClientConfig parseClientConfig(Integer dbType, Integer connectionType, Map<String, Object> config) {
        DatabaseTypeEnum databaseType = DatabaseTypeEnum.getByType(dbType);
        if (databaseType == null) {
            throw exception(DATASOURCE_CONFIG_DB_TYPE_NOT_SUPPORTED);
        }
        // 使用 Hutool 的 BeanUtil.toBean 进行转换
        // 它不会检查 Jackson 的 @JsonTypeInfo 注解
        try {
            // 将 connectionType 添加到 config Map 中
            Map<String, Object> configWithConnectionType = new java.util.HashMap<>(config);
            configWithConnectionType.put("connectionType", connectionType);
            return BeanUtil.toBean(configWithConnectionType, databaseType.getConfigClass());
        } catch (Exception e) {
            log.error("[parseClientConfig][转换配置失败，dbType={}, connectionType={}, config={}]", dbType, connectionType, config, e);
            throw exception(DATASOURCE_CONFIG_INVALID);
        }
    }

    /**
     * 清除缓存
     *
     * @param id 编号
     */
    private void clearCache(Long id) {
        DatabaseClient client = clientCache.remove(id);
        if (client != null) {
            client.close();
        }
    }

}

