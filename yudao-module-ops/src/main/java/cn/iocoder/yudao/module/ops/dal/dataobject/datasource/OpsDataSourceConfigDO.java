package cn.iocoder.yudao.module.ops.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.ops.framework.database.core.client.DatabaseClientConfig;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.*;

import java.lang.reflect.Field;

/**
 * 数据源配置 DO
 * <p>
 * 存储数据库连接配置信息
 *
 * @author 芋道源码
 */
@TableName(value = "ops_datasource_config", autoResultMap = true)
@KeySequence("ops_datasource_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpsDataSourceConfigDO extends BaseDO {

    /**
     * 主键 ID
     */
    @TableId
    private Long id;

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据库类型
     * <p>
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.datasource.DatabaseTypeEnum}
     */
    private Integer dbType;

    /**
     * 连接方式
     * <p>
     * 枚举 {@link cn.iocoder.yudao.module.ops.enums.datasource.ConnectionTypeEnum}
     */
    private Integer connectionType;

    /**
     * 连接配置（JSON 格式）
     * <p>
     * 根据不同的数据库类型，存储不同的配置对象
     * 例如：MySQLClientConfig、MongoDBClientConfig 等
     */
    @TableField(typeHandler = DatabaseClientConfigTypeHandler.class)
    private DatabaseClientConfig config;

    /**
     * 状态
     * <p>
     * 0-禁用，1-启用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 数据库客户端配置的类型处理器
     * <p>
     * 用于将 DatabaseClientConfig 对象序列化为 JSON 字符串存储到数据库
     * 以及从数据库读取 JSON 字符串反序列化为 DatabaseClientConfig 对象
     */
    public static class DatabaseClientConfigTypeHandler extends AbstractJsonTypeHandler<DatabaseClientConfig> {

        public DatabaseClientConfigTypeHandler(Class<?> type) {
            super(type);
        }

        public DatabaseClientConfigTypeHandler(Class<?> type, Field field) {
            super(type, field);
        }

        @Override
        public DatabaseClientConfig parse(String json) {
            return JsonUtils.parseObject(json, new TypeReference<DatabaseClientConfig>() {
            });
        }

        @Override
        public String toJson(DatabaseClientConfig obj) {
            return JsonUtils.toJsonString(obj);
        }

    }

}

