package cn.iocoder.yudao.module.ops.framework.database.core.model;

import lombok.Data;

import java.util.Map;

/**
 * 备份结果
 * <p>
 * 包含备份文件的字节数组和相关元数据
 *
 * @author 芋道源码
 */
@Data
public class BackupResult {

    /**
     * 备份文件内容（字节数组）
     */
    private byte[] content;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 备份详情信息
     * 例如：备份的数据库列表、表列表等
     */
    private Map<String, Object> backupInfo;

    /**
     * 建议的文件扩展名
     * 例如：.sql、.sql.gz、.dump 等
     */
    private String fileExtension;

}

