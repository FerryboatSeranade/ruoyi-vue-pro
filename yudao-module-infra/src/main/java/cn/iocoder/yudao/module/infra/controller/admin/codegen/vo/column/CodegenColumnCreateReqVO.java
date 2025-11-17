package cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.column;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 代码生成字段创建 Request VO")
@Data
public class CodegenColumnCreateReqVO {

    @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表编号不能为空")
    private Long tableId;

    @Schema(description = "字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "user_age")
    @NotNull(message = "字段名不能为空")
    private String columnName;

    @Schema(description = "字段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "varchar")
    @NotNull(message = "字段类型不能为空")
    private String dataType;

    @Schema(description = "字段长度", example = "255")
    private String columnLength;

    @Schema(description = "字段描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "年龄")
    @NotNull(message = "字段描述不能为空")
    private String columnComment;

    @Schema(description = "是否允许为空", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否允许为空不能为空")
    private Boolean nullable;

    @Schema(description = "默认值", example = "0")
    private String defaultValue;

    @Schema(description = "是否自增", example = "false")
    private Boolean autoIncrement;

    @Schema(description = "是否唯一", example = "false")
    private Boolean uniqueKey;

    @Schema(description = "额外属性", example = "on update current_timestamp")
    private String extra;

}

