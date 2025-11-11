package cn.iocoder.yudao.module.ops.enums.backup;

import cn.hutool.core.util.ArrayUtil;
import lombok.Getter;

/**
 * 备份类型枚举
 *
 * @author 芋道源码
 */
@Getter
public enum BackupTypeEnum {

    /**
     * 全量备份
     * 备份所有数据，适合数据量不大或首次备份的场景
     */
    FULL(1, "全量备份"),

    /**
     * 增量备份（待实现）
     * 仅备份自上次备份以来发生变化的数据
     * MySQL 可通过 binlog 实现
     */
    INCREMENTAL(2, "增量备份"),

    /**
     * 差异备份（待实现）
     * 备份自上次全量备份以来发生变化的数据
     */
    DIFFERENTIAL(3, "差异备份");

    /**
     * 类型
     */
    private final Integer type;

    /**
     * 名称
     */
    private final String name;

    /**
     * 构造函数
     */
    BackupTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    /**
     * 根据类型获取枚举
     *
     * @param type 类型
     * @return 枚举
     */
    public static BackupTypeEnum getByType(Integer type) {
        return ArrayUtil.firstMatch(o -> o.getType().equals(type), values());
    }

}

