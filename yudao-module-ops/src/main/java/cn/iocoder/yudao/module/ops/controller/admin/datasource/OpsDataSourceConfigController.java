package cn.iocoder.yudao.module.ops.controller.admin.datasource;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigPageReqVO;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigRespVO;
import cn.iocoder.yudao.module.ops.controller.admin.datasource.vo.DataSourceConfigSaveReqVO;
import cn.iocoder.yudao.module.ops.dal.dataobject.datasource.OpsDataSourceConfigDO;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 数据源配置 Controller
 *
 * @author 芋道源码
 */
@Tag(name = "管理后台 - Ops 数据源配置")
@RestController
@RequestMapping("/ops/datasource-config")
@Validated
public class OpsDataSourceConfigController {

    @Resource
    private OpsDataSourceConfigService dataSourceConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建数据源配置")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:create')")
    public CommonResult<Long> createDataSourceConfig(@Valid @RequestBody DataSourceConfigSaveReqVO createReqVO) {
        return success(dataSourceConfigService.createDataSourceConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据源配置")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:update')")
    public CommonResult<Boolean> updateDataSourceConfig(@Valid @RequestBody DataSourceConfigSaveReqVO updateReqVO) {
        dataSourceConfigService.updateDataSourceConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据源配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:delete')")
    public CommonResult<Boolean> deleteDataSourceConfig(@RequestParam("id") Long id) {
        dataSourceConfigService.deleteDataSourceConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得数据源配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:query')")
    public CommonResult<DataSourceConfigRespVO> getDataSourceConfig(@RequestParam("id") Long id) {
        OpsDataSourceConfigDO dataSourceConfig = dataSourceConfigService.getDataSourceConfig(id);
        return success(BeanUtils.toBean(dataSourceConfig, DataSourceConfigRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据源配置列表")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:query')")
    public CommonResult<List<DataSourceConfigRespVO>> getDataSourceConfigList() {
        List<OpsDataSourceConfigDO> list = dataSourceConfigService.getDataSourceConfigList();
        return success(BeanUtils.toBean(list, DataSourceConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得数据源配置分页")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:query')")
    public CommonResult<PageResult<DataSourceConfigRespVO>> getDataSourceConfigPage(@Valid DataSourceConfigPageReqVO pageReqVO) {
        PageResult<OpsDataSourceConfigDO> pageResult = dataSourceConfigService.getDataSourceConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DataSourceConfigRespVO.class));
    }

    @GetMapping("/test-connection")
    @Operation(summary = "测试数据源连接")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:test')")
    public CommonResult<Boolean> testConnection(@RequestParam("id") Long id) {
        return success(dataSourceConfigService.testConnection(id));
    }

    @GetMapping("/get-database-list")
    @Operation(summary = "获取数据库列表")
    @Parameter(name = "id", description = "数据源配置 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:query')")
    public CommonResult<List<String>> getDatabaseList(@RequestParam("id") Long id) {
        return success(dataSourceConfigService.getDatabaseList(id));
    }

    @GetMapping("/get-table-list")
    @Operation(summary = "获取表列表")
    @Parameter(name = "id", description = "数据源配置 ID", required = true, example = "1024")
    @Parameter(name = "database", description = "数据库名称", required = true, example = "test")
    @PreAuthorize("@ss.hasPermission('ops:datasource-config:query')")
    public CommonResult<List<String>> getTableList(@RequestParam("id") Long id,
                                                     @RequestParam("database") String database) {
        return success(dataSourceConfigService.getTableList(id, database));
    }

}

