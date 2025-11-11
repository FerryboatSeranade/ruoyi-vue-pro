package cn.iocoder.yudao.module.ops.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 数据源配置创建/修改 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 数据源配置创建/修改 Request VO")
@Data
public class DataSourceConfigSaveReqVO {

    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产环境MySQL")
    @NotBlank(message = "数据源名称不能为空")
    private String name;

    @Schema(description = "数据库类型，参见 DatabaseTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据库类型不能为空")
    private Integer dbType;

    @Schema(description = "连接方式，参见 ConnectionTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "连接方式不能为空")
    private Integer connectionType;

    @Schema(description = "连接配置，配置是动态参数，所以使用 Map 接收", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "连接配置不能为空")
    private Map<String, Object> config;

    @Schema(description = "状态，0-禁用，1-启用", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "生产环境的主数据库")
    private String remark;

}

