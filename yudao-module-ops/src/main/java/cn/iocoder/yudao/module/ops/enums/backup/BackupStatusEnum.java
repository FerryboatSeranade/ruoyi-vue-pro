package cn.iocoder.yudao.module.ops.enums.backup;

import cn.hutool.core.util.ArrayUtil;
import lombok.Getter;

/**
 * 备份状态枚举
 *
 * @author 芋道源码
 */
@Getter
public enum BackupStatusEnum {

    /**
     * 进行中
     * 备份任务正在执行
     */
    RUNNING(1, "进行中"),

    /**
     * 成功
     * 备份任务执行成功
     */
    SUCCESS(2, "成功"),

    /**
     * 失败
     * 备份任务执行失败
     */
    FAILED(3, "失败");

    /**
     * 状态
     */
    private final Integer status;

    /**
     * 名称
     */
    private final String name;

    /**
     * 构造函数
     */
    BackupStatusEnum(Integer status, String name) {
        this.status = status;
        this.name = name;
    }

    /**
     * 根据状态获取枚举
     *
     * @param status 状态
     * @return 枚举
     */
    public static BackupStatusEnum getByStatus(Integer status) {
        return ArrayUtil.firstMatch(o -> o.getStatus().equals(status), values());
    }

}

