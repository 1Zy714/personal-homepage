package com.personal.service.impl;

import com.personal.dto.tools.SqlExecuteResponse;
import com.personal.dto.tools.SqlExecuteResponse.ParamInfo;
import com.personal.dto.tools.SqlExecuteResponse.StatementResult;
import com.personal.service.SqlService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * SQL 自动注入服务实现
 */
@Service
public class SqlServiceImpl implements SqlService {

    private static final Logger log = LoggerFactory.getLogger(SqlServiceImpl.class);

    /** 占位符正则：${paramName} */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{(\\w+)\\}");

    /** 块注释正则 */
    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*[\\s\\S]*?\\*/");

    /** 单行注释正则 */
    private static final Pattern LINE_COMMENT = Pattern.compile("--[^\n]*");

    /** 单条 SQL 执行超时（秒） */
    private static final int QUERY_TIMEOUT_SECONDS = 30;

    /** 查询最大返回行数 */
    private static final int MAX_ROWS = 1000;

    private final DataSource dataSource;

    public SqlServiceImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public SqlExecuteResponse process(String sql, Map<String, String> params) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL 不能为空");
        }

        log.info("SQL 处理: length={}, hasParams={}", sql.length(), params != null && !params.isEmpty());

        // 1. 分割为独立语句
        List<ParsedStatement> statements = parseStatements(sql);
        if (statements.isEmpty()) {
            throw new IllegalArgumentException("未找到可执行的 SQL 语句");
        }

        // 2. 收集全部占位符
        Set<String> allPlaceholders = new LinkedHashSet<>();
        for (ParsedStatement stmt : statements) {
            allPlaceholders.addAll(extractPlaceholders(stmt.sql));
        }

        // 3. 构建响应
        SqlExecuteResponse response = new SqlExecuteResponse();
        response.setStatementCount(statements.size());

        // 4. 如果 params 为空且有占位符 → 仅分析，返回参数信息
        boolean needAnalyzeOnly = (params == null || params.isEmpty()) && !allPlaceholders.isEmpty();

        if (needAnalyzeOnly) {
            response.setParams(allPlaceholders.stream()
                    .map(ParamInfo::new)
                    .collect(Collectors.toList()));
            response.setResults(statements.stream()
                    .map(this::buildParamInfoResult)
                    .collect(Collectors.toList()));
            log.info("SQL 分析完成: {} 段语句, {} 个占位符", statements.size(), allPlaceholders.size());
            return response;
        }

        // 5. 参数替换并执行
        List<StatementResult> results = new ArrayList<>();
        for (ParsedStatement stmt : statements) {
            StatementResult sr = buildStatementResult(stmt);
            String execSql = substituteParams(stmt.sql, params);
            sr.setExecutedSql(execSql);

            // 检查是否仍有未替换的占位符
            Set<String> remaining = extractPlaceholders(execSql);
            if (!remaining.isEmpty()) {
                sr.setHasUnresolvedParams(true);
                sr.setUnresolvedParams(new ArrayList<>(remaining));
                results.add(sr);
                continue;
            }

            // 执行 SQL
            executeSingleStatement(sr, execSql);
            results.add(sr);
        }

        response.setResults(results);
        log.info("SQL 执行完成: {} 段语句", statements.size());
        return response;
    }

    // ====================================================================
    //  SQL 解析
    // ====================================================================

    /** 解析出的单条语句 */
    private static class ParsedStatement {
        String fullText;    // 原始文本（含注释）
        String comment;     // 前置注释
        String sql;         // SQL 主体
    }

    /** 将多段 SQL 按 ; 分割为独立语句 */
    private List<ParsedStatement> parseStatements(String sql) {
        List<ParsedStatement> result = new ArrayList<>();
        String[] parts = sql.split(";");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) continue;

            // 如果后面还有语句，补回分号（仅是分割符，不参与执行）
            ParsedStatement stmt = new ParsedStatement();
            stmt.fullText = part;
            stmt.comment = extractLeadingComment(part);
            stmt.sql = removeComments(part).trim();
            if (!stmt.sql.isEmpty()) {
                result.add(stmt);
            }
        }
        return result;
    }

    /** 提取 SQL 前的注释 */
    private String extractLeadingComment(String sql) {
        StringBuilder comment = new StringBuilder();
        String remaining = sql;
        boolean found = true;

        while (found) {
            found = false;
            String trimmed = remaining.trim();

            // 块注释开头
            if (trimmed.startsWith("/*")) {
                Matcher m = Pattern.compile("^/\\*[\\s\\S]*?\\*/").matcher(trimmed);
                if (m.find()) {
                    if (comment.length() > 0) comment.append("\n");
                    String c = m.group();
                    // 去除注释标记，取纯文本
                    String text = c.replaceAll("^/\\*\\s*", "")
                            .replaceAll("\\s*\\*/$", "")
                            .replaceAll("^\\*", "")
                            .trim();
                    comment.append(text);
                    remaining = trimmed.substring(m.end()).trim();
                    found = true;
                }
            }
            // 单行注释开头
            else if (trimmed.startsWith("--")) {
                Matcher m = Pattern.compile("^--[^\n]*").matcher(trimmed);
                if (m.find()) {
                    if (comment.length() > 0) comment.append("\n");
                    comment.append(m.group().replaceFirst("^--\\s*", "").trim());
                    remaining = trimmed.substring(m.end()).trim();
                    found = true;
                }
            }
        }

        return comment.toString();
    }

    /** 移除 SQL 中的注释 */
    private String removeComments(String sql) {
        String result = BLOCK_COMMENT.matcher(sql).replaceAll(" ");
        result = LINE_COMMENT.matcher(result).replaceAll(" ");
        return result;
    }

    /** 提取 SQL 中的 ${param} 占位符 */
    private Set<String> extractPlaceholders(String sql) {
        Set<String> placeholders = new LinkedHashSet<>();
        Matcher m = PLACEHOLDER_PATTERN.matcher(sql);
        while (m.find()) {
            placeholders.add(m.group(1));
        }
        return placeholders;
    }

    /** 替换占位符 */
    private String substituteParams(String sql, Map<String, String> params) {
        if (params == null || params.isEmpty()) return sql;
        StringBuffer sb = new StringBuffer();
        Matcher m = PLACEHOLDER_PATTERN.matcher(sql);
        while (m.find()) {
            String name = m.group(1);
            String value = params.get(name);
            if (value != null) {
                m.appendReplacement(sb, Matcher.quoteReplacement(value));
            } else {
                m.appendReplacement(sb, m.group(0)); // 保留原始占位符
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // ====================================================================
    //  响应构建
    // ====================================================================

    /** 仅分析模式的结果 */
    private StatementResult buildParamInfoResult(ParsedStatement stmt) {
        StatementResult sr = new StatementResult();
        sr.setOriginalSql(stmt.fullText);
        sr.setComment(stmt.comment);
        sr.setHasUnresolvedParams(true);
        Set<String> ph = extractPlaceholders(stmt.sql);
        sr.setUnresolvedParams(new ArrayList<>(ph));
        return sr;
    }

    /** 构建单条结果容器 */
    private StatementResult buildStatementResult(ParsedStatement stmt) {
        StatementResult sr = new StatementResult();
        sr.setOriginalSql(stmt.fullText);
        sr.setComment(stmt.comment);
        return sr;
    }

    // ====================================================================
    //  SQL 执行
    // ====================================================================

    /** 执行单条 SQL 并填充结果 */
    private void executeSingleStatement(StatementResult sr, String sql) {
        long start = System.currentTimeMillis();
        log.debug("执行 SQL: {}", sql);

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.setQueryTimeout(QUERY_TIMEOUT_SECONDS);

            boolean isResultSet = stmt.execute(sql);
            sr.setQuery(isResultSet);

            if (isResultSet) {
                try (ResultSet rs = stmt.getResultSet()) {
                    handleResultSet(sr, rs);
                }
            } else {
                sr.setAffectedRows(stmt.getUpdateCount());
            }

        } catch (SQLException e) {
            log.warn("SQL 执行失败: {}", e.getMessage());
            sr.setError(e.getMessage());
        }

        sr.setDurationMs(System.currentTimeMillis() - start);
    }

    /** 处理查询结果集 */
    private void handleResultSet(StatementResult sr, ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        List<String> columns = new ArrayList<>(columnCount);
        for (int i = 1; i <= columnCount; i++) {
            columns.add(meta.getColumnLabel(i));
        }
        sr.setColumns(columns);

        List<Map<String, Object>> rows = new ArrayList<>();
        int count = 0;
        while (rs.next()) {
            if (count >= MAX_ROWS) break;
            Map<String, Object> row = new LinkedHashMap<>(columnCount);
            for (int i = 1; i <= columnCount; i++) {
                Object val = rs.getObject(i);
                row.put(meta.getColumnLabel(i), val);
            }
            rows.add(row);
            count++;
        }
        sr.setRows(rows);
        sr.setAffectedRows(rows.size());
    }
}
