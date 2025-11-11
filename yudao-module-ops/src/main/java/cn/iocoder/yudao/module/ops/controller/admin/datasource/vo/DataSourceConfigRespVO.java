package cn.iocoder.yudao.module.ops.controller.admin.datasource.vo;

import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据源配置 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 数据源配置 Response VO")
@Data
public class DataSourceConfigRespVO {

    @Schema(description = "主键 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产环境MySQL")
    private String name;

    @Schema(description = "数据库类型，参见 DatabaseTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer dbType;

    @Schema(description = "连接方式，参见 ConnectionTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer connectionType;

    @Schema(description = "连接配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private DatabaseClientConfig config;

    @Schema(description = "状态，0-禁用，1-启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "备注", example = "生产环境的主数据库")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}

