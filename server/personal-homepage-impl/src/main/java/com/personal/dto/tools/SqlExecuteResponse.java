package com.personal.dto.tools;

import java.util.List;
import java.util.Map;

/**
 * SQL 执行响应
 */
public class SqlExecuteResponse {

    /** 检测到的占位符参数列表（仅分析阶段返回） */
    private List<ParamInfo> params;

    /** 解析出的 SQL 语句数量 */
    private int statementCount;

    /** 各段 SQL 执行（或分析）结果 */
    private List<StatementResult> results;

    public List<ParamInfo> getParams() { return params; }
    public void setParams(List<ParamInfo> params) { this.params = params; }

    public int getStatementCount() { return statementCount; }
    public void setStatementCount(int statementCount) { this.statementCount = statementCount; }

    public List<StatementResult> getResults() { return results; }
    public void setResults(List<StatementResult> results) { this.results = results; }

    // ========== 参数信息 ==========

    public static class ParamInfo {
        private String name;

        public ParamInfo() {}
        public ParamInfo(String name) { this.name = name; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    // ========== 单条 SQL 执行结果 ==========

    public static class StatementResult {
        /** 原始 SQL（含注释） */
        private String originalSql;
        /** 提取的注释 */
        private String comment;
        /** 参数替换后的实际执行 SQL */
        private String executedSql;
        /** 是否有占位符未替换 */
        private boolean hasUnresolvedParams;
        /** 检测到的占位符 */
        private List<String> unresolvedParams;
        /** 执行耗时（毫秒） */
        private long durationMs;
        /** 查询结果列名（仅 SELECT） */
        private List<String> columns;
        /** 查询结果数据行 */
        private List<Map<String, Object>> rows;
        /** 影响行数（非 SELECT） */
        private int affectedRows;
        /** 是否查询语句 */
        private boolean query;
        /** 错误信息（执行失败时） */
        private String error;

        public String getOriginalSql() { return originalSql; }
        public void setOriginalSql(String originalSql) { this.originalSql = originalSql; }

        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }

        public String getExecutedSql() { return executedSql; }
        public void setExecutedSql(String executedSql) { this.executedSql = executedSql; }

        public boolean isHasUnresolvedParams() { return hasUnresolvedParams; }
        public void setHasUnresolvedParams(boolean hasUnresolvedParams) { this.hasUnresolvedParams = hasUnresolvedParams; }

        public List<String> getUnresolvedParams() { return unresolvedParams; }
        public void setUnresolvedParams(List<String> unresolvedParams) { this.unresolvedParams = unresolvedParams; }

        public long getDurationMs() { return durationMs; }
        public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

        public List<String> getColumns() { return columns; }
        public void setColumns(List<String> columns) { this.columns = columns; }

        public List<Map<String, Object>> getRows() { return rows; }
        public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }

        public int getAffectedRows() { return affectedRows; }
        public void setAffectedRows(int affectedRows) { this.affectedRows = affectedRows; }

        public boolean isQuery() { return query; }
        public void setQuery(boolean query) { this.query = query; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
