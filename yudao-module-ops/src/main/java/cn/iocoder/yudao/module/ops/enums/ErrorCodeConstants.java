package cn.iocoder.yudao.module.ops.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Ops 错误码枚举类
 * <p>
 * ops 系统，使用 1-050-000-000 段
 *
 * @author 芋道源码
 */
public interface ErrorCodeConstants {

    // ========== 数据源配置 1-050-001-000 ==========
    ErrorCode DATASOURCE_CONFIG_NOT_EXISTS = new ErrorCode(1_050_001_000, "数据源配置不存在");
    ErrorCode DATASOURCE_CONFIG_NAME_DUPLICATE = new ErrorCode(1_050_001_001, "数据源配置名称已存在");
    ErrorCode DATASOURCE_CONFIG_CONNECTION_FAILED = new ErrorCode(1_050_001_002, "数据源连接失败");
    ErrorCode DATASOURCE_CONFIG_DISABLED = new ErrorCode(1_050_001_003, "数据源已禁用");
    ErrorCode DATASOURCE_CONFIG_IN_USE = new ErrorCode(1_050_001_004, "数据源正在被备份任务使用，无法删除");
    ErrorCode DATASOURCE_CONFIG_DB_TYPE_NOT_SUPPORTED = new ErrorCode(1_050_001_005, "不支持的数据库类型");
    ErrorCode DATASOURCE_CONFIG_INVALID = new ErrorCode(1_050_001_006, "数据源配置格式不正确");

    // ========== 备份任务 1-050-002-000 ==========
    ErrorCode BACKUP_TASK_NOT_EXISTS = new ErrorCode(1_050_002_000, "备份任务不存在");
    ErrorCode BACKUP_TASK_NAME_DUPLICATE = new ErrorCode(1_050_002_001, "备份任务名称已存在");
    ErrorCode BACKUP_TASK_CRON_INVALID = new ErrorCode(1_050_002_002, "CRON表达式格式不正确");
    ErrorCode BACKUP_TASK_RUNNING = new ErrorCode(1_050_002_003, "备份任务正在运行中");
    ErrorCode BACKUP_TASK_STOPPED = new ErrorCode(1_050_002_004, "备份任务已停止");

    // ========== 备份记录 1-050-003-000 ==========
    ErrorCode BACKUP_RECORD_NOT_EXISTS = new ErrorCode(1_050_003_000, "备份记录不存在");
    ErrorCode BACKUP_RECORD_FILE_NOT_EXISTS = new ErrorCode(1_050_003_001, "备份文件不存在");
    ErrorCode BACKUP_RECORD_RUNNING = new ErrorCode(1_050_003_002, "备份正在进行中，无法删除");


    // ========== 代码生成 - 自动添加 ==========
    ErrorCode TEST123_NOT_EXISTS = new ErrorCode(1001004007, "代码生成错误：test123 not exists");
}

