package cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备份任务 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 备份任务 Response VO")
@Data
public class BackupTaskRespVO {

    @Schema(description = "主键 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "每日备份生产数据库")
    private String name;

    @Schema(description = "数据源 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "文件存储配置 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long fileConfigId;

    @Schema(description = "备份类型，参见 BackupTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer backupType;

    @Schema(description = "备份粒度，参见 BackupGranularityEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer backupGranularity;

    @Schema(description = "备份范围（JSON 格式）", example = "{\"databases\":[\"db1\",\"db2\"]}")
    private String backupScope;

    @Schema(description = "文件名模式", requiredMode = Schema.RequiredMode.REQUIRED, example = "{datasource}_{database}_{datetime}.sql")
    private String filenamePattern;

    @Schema(description = "CRON 表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 0 2 * * ?")
    private String cronExpression;

    @Schema(description = "保留天数，0 表示永久保留", example = "30")
    private Integer retentionDays;

    @Schema(description = "状态，0-停止，1-运行", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "备注", example = "每天凌晨 2 点备份生产数据库")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}

