package com.personal.service;

import com.personal.dto.tools.SqlExecuteResponse;

import java.util.Map;

/**
 * SQL 自动注入与分析服务
 */
public interface SqlService {

    /**
     * 分析并执行 SQL
     *
     * @param sql    多段 SQL 模板（以 ; 分隔）
     * @param params 参数值映射（null 或空 = 仅分析不执行）
     * @return 分析/执行结果
     */
    SqlExecuteResponse process(String sql, Map<String, String> params);
}
