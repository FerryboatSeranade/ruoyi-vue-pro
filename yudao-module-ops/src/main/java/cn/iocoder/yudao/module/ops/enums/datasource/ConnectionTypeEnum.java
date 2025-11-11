package cn.iocoder.yudao.module.ops.enums.datasource;

import cn.hutool.core.util.ArrayUtil;
import lombok.Getter;

/**
 * 连接方式枚举
 *
 * @author 芋道源码
 */
@Getter
public enum ConnectionTypeEnum {

    /**
     * 直连方式
     * 直接通过 IP、端口、用户名、密码连接数据库
     */
    DIRECT(1, "直连"),

    /**
     * Docker 容器方式（SSH 隧道）
     * 通过 SSH 连接到宿主机，然后进入 Docker 容器执行备份命令
     * 适用于数据库运行在 Docker 容器中，且端口未对外暴露的场景
     */
    DOCKER_SSH(2, "Docker容器(SSH隧道)");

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
    ConnectionTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    /**
     * 根据类型获取枚举
     *
     * @param type 类型
     * @return 枚举
     */
    public static ConnectionTypeEnum getByType(Integer type) {
        return ArrayUtil.firstMatch(o -> o.getType().equals(type), values());
    }

}

