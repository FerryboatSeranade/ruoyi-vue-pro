package cn.iocoder.yudao.module.ops.controller.admin.datasource.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 数据源配置分页 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 数据源配置分页 Request VO")
@Data
public class DataSourceConfigPageReqVO extends PageParam {

    @Schema(description = "数据源名称", example = "生产环境MySQL")
    private String name;

    @Schema(description = "数据库类型，参见 DatabaseTypeEnum 枚举类", example = "1")
    private Integer dbType;

    @Schema(description = "连接方式，参见 ConnectionTypeEnum 枚举类", example = "1")
    private Integer connectionType;

    @Schema(description = "状态，0-禁用，1-启用", example = "1")
    private Integer status;

    @Schema(description = "创建时间", example = "[2022-07-01 00:00:00, 2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

