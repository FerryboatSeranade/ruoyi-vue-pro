package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - 代码生成写入项目 Response VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodegenWriteRespVO {

    @Schema(description = "成功写入的文件数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer successCount;

    @Schema(description = "跳过的文件数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer skipCount;

    @Schema(description = "失败的文件数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer failCount;

    @Schema(description = "冲突的文件列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ConflictFile> conflictFiles;

    @Schema(description = "成功写入的文件列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> successFiles;

    @Schema(description = "失败的文件列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<FailFile> failFiles;

    @Schema(description = "冲突文件信息")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConflictFile {

        @Schema(description = "文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "yudao-module-system/src/main/java/.../UserController.java")
        private String filePath;

        @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long fileSize;

        @Schema(description = "最后修改时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-11-16 14:30:22")
        private String lastModified;

    }

    @Schema(description = "失败文件信息")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailFile {

        @Schema(description = "文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "yudao-module-system/src/main/java/.../UserController.java")
        private String filePath;

        @Schema(description = "失败原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "无权限写入")
        private String reason;

    }

}

