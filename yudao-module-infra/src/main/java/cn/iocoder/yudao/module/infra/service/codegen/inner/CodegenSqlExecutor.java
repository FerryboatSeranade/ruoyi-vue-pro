package cn.iocoder.yudao.module.infra.service.codegen.inner;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.CodegenExecuteSqlRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 代码生成SQL执行器
 * 负责执行生成的菜单和权限SQL
 *
 * @author AI Assistant
 */
@Component
@Slf4j
public class CodegenSqlExecutor {

    /**
     * 自动执行SQL开关配置键
     */
    private static final String CONFIG_KEY_AUTO_EXECUTE_SQL = "codegen.auto.execute.sql.enabled";

    @Resource
    private ConfigService configService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private CodegenPathResolver pathResolver;

    /**
     * 执行SQL
     *
     * @param codes 生成的代码 Map，key 为文件路径，value 为文件内容
     * @return 执行结果
     */
    @Transactional(rollbackFor = Exception.class)
    public CodegenExecuteSqlRespVO executeSql(Map<String, String> codes) {
        // 检查是否启用自动执行SQL
        ConfigDO autoExecuteConfig = configService.getConfigByKey(CONFIG_KEY_AUTO_EXECUTE_SQL);
        String autoExecuteEnabled = autoExecuteConfig != null ? autoExecuteConfig.getValue() : null;
        if (!"true".equalsIgnoreCase(autoExecuteEnabled)) {
            log.info("[executeSql][自动执行SQL功能未启用，跳过执行]");
            return CodegenExecuteSqlRespVO.builder()
                    .successCount(0)
                    .failCount(0)
                    .successSqls(new ArrayList<>())
                    .failSqls(new ArrayList<>())
                    .build();
        }

        List<String> successSqls = new ArrayList<>();
        List<CodegenExecuteSqlRespVO.FailSql> failSqls = new ArrayList<>();

        // 提取SQL文件
        for (Map.Entry<String, String> entry : codes.entrySet()) {
            String filePath = entry.getKey();
            String content = entry.getValue();

            // 只处理SQL文件
            if (!pathResolver.isSqlFile(filePath)) {
                continue;
            }

            // 解析SQL语句
            List<String> sqlStatements = parseSqlStatements(content);

            // 执行每条SQL
            for (String sql : sqlStatements) {
                try {
                    jdbcTemplate.execute(sql);
                    successSqls.add(sql);
                    log.info("[executeSql][成功执行SQL：{}]", sql);
                } catch (Exception e) {
                    log.error("[executeSql][执行SQL失败：{}]", sql, e);
                    failSqls.add(CodegenExecuteSqlRespVO.FailSql.builder()
                            .sql(sql)
                            .reason(e.getMessage())
                            .build());
                }
            }
        }

        return CodegenExecuteSqlRespVO.builder()
                .successCount(successSqls.size())
                .failCount(failSqls.size())
                .successSqls(successSqls)
                .failSqls(failSqls)
                .build();
    }

    /**
     * 解析SQL语句
     * 将SQL文件内容按分号分割成多条SQL语句
     *
     * @param content SQL文件内容
     * @return SQL语句列表
     */
    private List<String> parseSqlStatements(String content) {
        List<String> statements = new ArrayList<>();

        if (StrUtil.isBlank(content)) {
            return statements;
        }

        // 按分号分割
        String[] lines = content.split(";");

        for (String line : lines) {
            // 去除注释和空白
            String sql = cleanSql(line);
            if (StrUtil.isNotBlank(sql)) {
                statements.add(sql);
            }
        }

        return statements;
    }

    /**
     * 清理SQL语句
     * 移除注释和多余的空白
     *
     * @param sql SQL语句
     * @return 清理后的SQL
     */
    private String cleanSql(String sql) {
        if (StrUtil.isBlank(sql)) {
            return "";
        }

        // 移除单行注释
        String[] lines = sql.split("\n");
        StringBuilder cleaned = new StringBuilder();

        for (String line : lines) {
            // 跳过注释行
            String trimmed = line.trim();
            if (trimmed.startsWith("--") || trimmed.startsWith("#")) {
                continue;
            }

            // 移除行内注释
            int commentIndex = line.indexOf("--");
            if (commentIndex > 0) {
                line = line.substring(0, commentIndex);
            }

            cleaned.append(line).append("\n");
        }

        return cleaned.toString().trim();
    }

}

