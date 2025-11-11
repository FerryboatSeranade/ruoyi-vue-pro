package cn.iocoder.yudao.module.ops.framework.database.core.model;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 备份选项
 * <p>
 * 用于指定备份的范围和参数
 *
 * @author 芋道源码
 */
@Data
public class BackupOptions {

    /**
     * 备份粒度
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.backup.BackupGranularityEnum}
     */
    private Integer granularity;

    /**
     * 数据库级别：指定数据库列表
     * 当 granularity = DATABASE 时使用
     */
    private List<String> databases;

    /**
     * 表级别：数据库 -> 表映射
     * 当 granularity = TABLE 时使用
     * key: 数据库名
     * value: 表名列表
     */
    private Map<String, List<String>> tables;

    /**
     * 排除的数据库
     */
    private List<String> excludeDatabases;

    /**
     * 排除的表
     * key: 数据库名
     * value: 表名列表
     */
    private Map<String, List<String>> excludeTables;

    /**
     * 是否压缩
     */
    private Boolean compress = true;

    /**
     * 其他自定义参数
     */
    private Map<String, Object> extraParams;

}

