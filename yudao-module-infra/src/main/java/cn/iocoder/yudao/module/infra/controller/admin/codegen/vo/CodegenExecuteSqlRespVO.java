package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - 代码生成执行SQL Response VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodegenExecuteSqlRespVO {

    @Schema(description = "执行成功的SQL数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    private Integer successCount;

    @Schema(description = "执行失败的SQL数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer failCount;

    @Schema(description = "执行成功的SQL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> successSqls;

    @Schema(description = "执行失败的SQL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<FailSql> failSqls;

    @Schema(description = "失败SQL信息")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailSql {

        @Schema(description = "SQL语句", requiredMode = Schema.RequiredMode.REQUIRED, example = "INSERT INTO system_menu ...")
        private String sql;

        @Schema(description = "失败原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "Duplicate entry")
        private String reason;

    }

}

