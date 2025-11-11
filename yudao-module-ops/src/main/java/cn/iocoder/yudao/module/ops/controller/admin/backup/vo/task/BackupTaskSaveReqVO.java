package cn.iocoder.yudao.module.ops.controller.admin.backup.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 备份任务创建/修改 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 备份任务创建/修改 Request VO")
@Data
public class BackupTaskSaveReqVO {

    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "每日备份生产数据库")
    @NotBlank(message = "任务名称不能为空")
    private String name;

    @Schema(description = "数据源 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源 ID 不能为空")
    private Long datasourceId;

    @Schema(description = "文件存储配置 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "文件存储配置 ID 不能为空")
    private Long fileConfigId;

    @Schema(description = "备份类型，参见 BackupTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "备份类型不能为空")
    private Integer backupType;

    @Schema(description = "备份粒度，参见 BackupGranularityEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "备份粒度不能为空")
    private Integer backupGranularity;

    @Schema(description = "备份范围（JSON 格式）", example = "{\"databases\":[\"db1\",\"db2\"]}")
    private String backupScope;

    @Schema(description = "文件名模式", requiredMode = Schema.RequiredMode.REQUIRED, example = "{datasource}_{database}_{datetime}.sql")
    @NotBlank(message = "文件名模式不能为空")
    private String filenamePattern;

    @Schema(description = "CRON 表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 0 2 * * ?")
    @NotBlank(message = "CRON 表达式不能为空")
    private String cronExpression;

    @Schema(description = "保留天数，0 表示永久保留", example = "30")
    private Integer retentionDays;

    @Schema(description = "状态，0-停止，1-运行", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "每天凌晨 2 点备份生产数据库")
    private String remark;

}

