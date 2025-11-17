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
        log.info("[executeSql][========== SQL自动执行开始 ==========]");
        log.info("[executeSql][收到 {} 个文件]", codes.size());

        // 检查是否启用自动执行SQL
        ConfigDO autoExecuteConfig = configService.getConfigByKey(CONFIG_KEY_AUTO_EXECUTE_SQL);
        String autoExecuteEnabled = autoExecuteConfig != null ? autoExecuteConfig.getValue() : null;
        log.info("[executeSql][配置项 {} = {}]", CONFIG_KEY_AUTO_EXECUTE_SQL, autoExecuteEnabled);

        if (!"true".equalsIgnoreCase(autoExecuteEnabled)) {
            log.warn("[executeSql][⚠️ 自动执行SQL功能未启用，跳过执行]");
            log.info("[executeSql][提示：请在【基础设施】→【参数配置】中设置 {} = true]", CONFIG_KEY_AUTO_EXECUTE_SQL);
            log.info("[executeSql][========== SQL自动执行结束 ==========]");
            return CodegenExecuteSqlRespVO.builder()
                    .successCount(0)
                    .failCount(0)
                    .successSqls(new ArrayList<>())
                    .failSqls(new ArrayList<>())
                    .build();
        }

        log.info("[executeSql][✅ 功能已启用]");

        List<String> successSqls = new ArrayList<>();
        List<CodegenExecuteSqlRespVO.FailSql> failSqls = new ArrayList<>();

        // 提取SQL文件
        int sqlFileCount = 0;
        for (Map.Entry<String, String> entry : codes.entrySet()) {
            String filePath = entry.getKey();
            String content = entry.getValue();

            log.debug("[executeSql][检查文件: {}]", filePath);

            // 只处理SQL文件
            if (!pathResolver.isSqlFile(filePath)) {
                log.debug("[executeSql][  → 跳过（非SQL文件）]");
                continue;
            }

            sqlFileCount++;
            log.info("[executeSql][发现SQL文件 #{}: {}]", sqlFileCount, filePath);
            log.info("[executeSql][文件内容长度: {} 字符]", content.length());
            log.debug("[executeSql][文件内容:\n{}]", content);

            // 解析SQL语句
            List<String> sqlStatements = parseSqlStatements(content);
            log.info("[executeSql][解析出 {} 条SQL语句]", sqlStatements.size());

            // 执行每条SQL
            int statementIndex = 0;
            for (String sql : sqlStatements) {
                statementIndex++;
                log.info("[executeSql][准备执行第 {}/{} 条SQL]", statementIndex, sqlStatements.size());
                log.info("[executeSql][SQL内容: {}]", sql.length() > 200 ? sql.substring(0, 200) + "..." : sql);

                try {
                    jdbcTemplate.execute(sql);
                    successSqls.add(sql);
                    log.info("[executeSql][✅ 第 {}/{} 条SQL执行成功]", statementIndex, sqlStatements.size());
                } catch (Exception e) {
                    log.error("[executeSql][❌ 第 {}/{} 条SQL执行失败]", statementIndex, sqlStatements.size());
                    log.error("[executeSql][失败原因: {}]", e.getMessage());
                    log.error("[executeSql][完整SQL: {}]", sql);
                    failSqls.add(CodegenExecuteSqlRespVO.FailSql.builder()
                            .sql(sql)
                            .reason(e.getMessage())
                            .build());
                }
            }
        }

        log.info("[executeSql][========== 执行结果汇总 ==========]");
        log.info("[executeSql][发现SQL文件数: {}]", sqlFileCount);
        log.info("[executeSql][成功执行: {} 条]", successSqls.size());
        log.info("[executeSql][执行失败: {} 条]", failSqls.size());

        if (successSqls.size() > 0) {
            log.info("[executeSql][成功的SQL:]");
            for (int i = 0; i < successSqls.size(); i++) {
                String sql = successSqls.get(i);
                log.info("[executeSql][  {}. {}]", i + 1, sql.length() > 100 ? sql.substring(0, 100) + "..." : sql);
            }
        }

        if (failSqls.size() > 0) {
            log.warn("[executeSql][失败的SQL:]");
            for (int i = 0; i < failSqls.size(); i++) {
                CodegenExecuteSqlRespVO.FailSql failSql = failSqls.get(i);
                log.warn("[executeSql][  {}. SQL: {}]", i + 1, failSql.getSql().length() > 100 ? failSql.getSql().substring(0, 100) + "..." : failSql.getSql());
                log.warn("[executeSql][     原因: {}]", failSql.getReason());
            }
        }

        log.info("[executeSql][========== SQL自动执行结束 ==========]");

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
            log.debug("[parseSqlStatements][内容为空，返回空列表]");
            return statements;
        }

        log.debug("[parseSqlStatements][开始解析SQL，内容长度: {}]", content.length());

        // 按分号分割
        String[] lines = content.split(";");
        log.debug("[parseSqlStatements][按分号分割后得到 {} 段]", lines.length);

        int validCount = 0;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            log.debug("[parseSqlStatements][处理第 {}/{} 段，长度: {}]", i + 1, lines.length, line.length());

            // 去除注释和空白
            String sql = cleanSql(line);
            if (StrUtil.isNotBlank(sql)) {
                validCount++;
                statements.add(sql);
                log.debug("[parseSqlStatements][  → 有效SQL #{}: {}]", validCount, sql.length() > 50 ? sql.substring(0, 50) + "..." : sql);
            } else {
                log.debug("[parseSqlStatements][  → 跳过（空白或注释）]");
            }
        }

        log.debug("[parseSqlStatements][解析完成，有效SQL数: {}]", statements.size());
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

