package cn.iocoder.yudao.module.ops.dal.dataobject.backup;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 备份任务 DO
 * <p>
 * 存储数据库备份任务配置信息
 *
 * @author 芋道源码
 */
@TableName("ops_backup_task")
@KeySequence("ops_backup_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BackupTaskDO extends BaseDO {

    /**
     * 主键 ID
     */
    @TableId
    private Long id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 数据源 ID
     * <p>
     * 逻辑关联 ops_datasource_config.id
     */
    private Long datasourceId;

    /**
     * 文件存储配置 ID
     * <p>
     * 逻辑关联 infra_file_config.id
     */
    private Long fileConfigId;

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
     * 备份范围（JSON 格式）
     * <p>
     * 根据备份粒度存储不同的内容
     * 例如：数据库列表、表列表等
     */
    private String backupScope;

    /**
     * 文件名模式
     * <p>
     * 支持占位符：{datasource}、{database}、{date}、{time}、{datetime}、{timestamp}、{type}
     */
    private String filenamePattern;

    /**
     * CRON 表达式
     * <p>
     * 用于定时任务调度
     */
    private String cronExpression;

    /**
     * 保留天数
     * <p>
     * 0 表示永久保留
     */
    private Integer retentionDays;

    /**
     * 状态
     * <p>
     * 0-停止，1-运行
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}

