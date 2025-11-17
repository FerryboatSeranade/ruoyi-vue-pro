package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.column;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 代码生成字段同步到数据库 Response VO")
@Data
@Builder
public class CodegenSyncColumnToDBRespVO {

    @Schema(description = "成功执行的SQL数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    private Integer successCount;

    @Schema(description = "失败执行的SQL数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer failCount;

    @Schema(description = "成功执行的SQL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> successSqls;

    @Schema(description = "失败执行的SQL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<FailSql> failSqls;

    @Schema(description = "失败的SQL信息")
    @Data
    @Builder
    public static class FailSql {

        @Schema(description = "SQL语句", requiredMode = Schema.RequiredMode.REQUIRED)
        private String sql;

        @Schema(description = "失败原因", requiredMode = Schema.RequiredMode.REQUIRED)
        private String reason;

    }

}

