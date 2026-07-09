package com.personal.dto.tools;

import java.util.Map;

/**
 * SQL 执行请求
 */
public class SqlExecuteRequest {

    /** 多段 SQL 模板，以 ; 分隔 */
    private String sql;

    /** 参数名 → 参数值（若为 null 则只分析不执行） */
    private Map<String, String> params;

    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }

    public Map<String, String> getParams() { return params; }
    public void setParams(Map<String, String> params) { this.params = params; }
}
