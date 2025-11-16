package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 代码生成写入项目 Request VO")
@Data
public class CodegenWriteReqVO {

    @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表编号不能为空")
    private Long tableId;

    @Schema(description = "冲突处理策略", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "冲突处理策略不能为空")
    private Integer conflictStrategy;

    /**
     * 冲突处理策略枚举
     */
    public interface ConflictStrategy {
        /**
         * 跳过冲突文件
         */
        int SKIP = 1;
        /**
         * 直接覆盖
         */
        int OVERWRITE = 2;
        /**
         * 备份后覆盖
         */
        int BACKUP_AND_OVERWRITE = 3;
    }

}

