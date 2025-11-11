package cn.iocoder.yudao.module.ops.framework.database.core.client;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * 数据库客户端配置接口
 * <p>
 * 使用 Jackson 的 @JsonTypeInfo 注解，实现多态序列化和反序列化
 * 这样可以将不同类型的配置（MySQL、MongoDB 等）统一存储在数据库的 config 字段中
 *
 * @author 芋道源码
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public interface DatabaseClientConfig {
}

