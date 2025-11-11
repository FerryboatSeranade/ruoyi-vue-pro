package cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 备份记录分页 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 备份记录分页 Request VO")
@Data
public class BackupRecordPageReqVO extends PageParam {

    @Schema(description = "任务 ID", example = "1")
    private Long taskId;

    @Schema(description = "数据源 ID", example = "1")
    private Long datasourceId;

    @Schema(description = "备份状态，参见 BackupStatusEnum 枚举类", example = "2")
    private Integer backupStatus;

    @Schema(description = "创建时间", example = "[2022-07-01 00:00:00, 2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

