package cn.iocoder.yudao.module.ops.controller.admin.backup.vo.record;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备份记录 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "管理后台 - 备份记录 Response VO")
@Data
public class BackupRecordRespVO {

    @Schema(description = "主键 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "任务 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long taskId;

    @Schema(description = "任务名称", example = "每日备份")
    private String taskName;

    @Schema(description = "数据源 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "数据源名称", example = "生产环境MySQL")
    private String datasourceName;

    @Schema(description = "备份类型，参见 BackupTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer backupType;

    @Schema(description = "备份粒度，参见 BackupGranularityEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer backupGranularity;

    @Schema(description = "备份文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "/backup/mysql_20240101_020000.sql")
    private String filePath;

    @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024000")
    private Long fileSize;

    @Schema(description = "备份状态，参见 BackupStatusEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer backupStatus;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "耗时（秒）", example = "120")
    private Integer duration;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "备份详情（JSON 格式）", example = "{\"databases\":[\"db1\",\"db2\"]}")
    private String backupInfo;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}

