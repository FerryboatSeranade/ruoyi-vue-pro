package cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 备份任务分页 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 备份任务分页 Request VO")
@Data
public class BackupTaskPageReqVO extends PageParam {

    @Schema(description = "任务名称", example = "每日备份生产数据库")
    private String name;

    @Schema(description = "数据源 ID", example = "1")
    private Long datasourceId;

    @Schema(description = "备份类型，参见 BackupTypeEnum 枚举类", example = "1")
    private Integer backupType;

    @Schema(description = "备份粒度，参见 BackupGranularityEnum 枚举类", example = "1")
    private Integer backupGranularity;

    @Schema(description = "状态，0-停止，1-运行", example = "1")
    private Integer status;

    @Schema(description = "创建时间", example = "[2022-07-01 00:00:00, 2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

