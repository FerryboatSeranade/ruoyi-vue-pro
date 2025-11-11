package cn.iocoder.yudao.module.ops.dal.dataobject.backup;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 备份记录 DO
 * <p>
 * 存储数据库备份执行记录
 *
 * @author 芋道源码
 */
@TableName("ops_backup_record")
@KeySequence("ops_backup_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BackupRecordDO extends BaseDO {

    /**
     * 主键 ID
     */
    @TableId
    private Long id;

    /**
     * 任务 ID
     * <p>
     * 逻辑关联 ops_backup_task.id
     */
    private Long taskId;

    /**
     * 数据源 ID
     * <p>
     * 逻辑关联 ops_datasource_config.id
     */
    private Long datasourceId;

    /**
     * 备份类型
     * <p>
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.backup.BackupTypeEnum}
     */
    private Integer backupType;

    /**
     * 备份粒度
     * <p>
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.backup.BackupGranularityEnum}
     */
    private Integer backupGranularity;

    /**
     * 备份文件 URL
     * <p>
     * 存储在文件存储系统中的访问地址
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 备份状态
     * <p>
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.backup.BackupStatusEnum}
     */
    private Integer backupStatus;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 耗时（秒）
     */
    private Integer duration;

    /**
     * 错误信息
     * <p>
     * 当备份失败时记录错误信息
     */
    private String errorMessage;

    /**
     * 备份详情（JSON 格式）
     * <p>
     * 包含备份的数据库、表等详细信息
     */
    private String backupInfo;

}

