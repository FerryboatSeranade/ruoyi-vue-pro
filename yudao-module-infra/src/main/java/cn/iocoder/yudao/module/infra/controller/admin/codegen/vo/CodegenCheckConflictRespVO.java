package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - 代码生成检查冲突 Response VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodegenCheckConflictRespVO {

    @Schema(description = "是否有冲突", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean hasConflict;

    @Schema(description = "冲突文件数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer conflictCount;

    @Schema(description = "冲突文件列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ConflictFile> conflictFiles;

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

        @Schema(description = "文件内容是否相同", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
        private Boolean contentSame;

    }

}

