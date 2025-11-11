package cn.iocoder.yudao.module.ops.enums.backup;

import cn.hutool.core.util.ArrayUtil;
import lombok.Getter;

/**
 * 备份粒度枚举
 *
 * @author 芋道源码
 */
@Getter
public enum BackupGranularityEnum {

    /**
     * 实例级别
     * 备份整个数据库实例的所有数据库
     */
    INSTANCE(1, "实例级别"),

    /**
     * 数据库级别
     * 备份指定的一个或多个数据库
     */
    DATABASE(2, "数据库级别"),

    /**
     * 表/集合级别
     * 备份指定数据库中的指定表（MySQL）或集合（MongoDB）
     */
    TABLE(3, "表/集合级别");

    /**
     * 粒度
     */
    private final Integer granularity;

    /**
     * 名称
     */
    private final String name;

    /**
     * 构造函数
     */
    BackupGranularityEnum(Integer granularity, String name) {
        this.granularity = granularity;
        this.name = name;
    }

    /**
     * 根据粒度获取枚举
     *
     * @param granularity 粒度
     * @return 枚举
     */
    public static BackupGranularityEnum getByGranularity(Integer granularity) {
        return ArrayUtil.firstMatch(o -> o.getGranularity().equals(granularity), values());
    }

}

