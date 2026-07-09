package com.personal.controller;

import com.personal.common.Result;
import com.personal.dto.tools.SqlExecuteRequest;
import com.personal.dto.tools.SqlExecuteResponse;
import com.personal.service.SqlService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * SQL 自动注入控制器
 */
@RestController
@RequestMapping("/api/tools/sql")
public class SqlController {

    private static final Logger log = LoggerFactory.getLogger(SqlController.class);

    private final SqlService sqlService;

    public SqlController(SqlService sqlService) {
        this.sqlService = sqlService;
    }

    /**
     * 分析并执行 SQL
     * <p>
     * 流程：
     * 1. 用户提交 SQL 模板 → 系统分析占位符
     * 2. 如有占位符，返回参数列表，用户填写参数值
     * 3. 用户提交 SQL + 参数值 → 系统替换后执行
     * 4. 返回每段 SQL 的执行结果
     */
    @PostMapping("/execute")
    public Result<SqlExecuteResponse> execute(@RequestBody SqlExecuteRequest request) {
        log.info("SQL 执行请求: sqlLength={}, params={}",
                request.getSql() != null ? request.getSql().length() : 0,
                request.getParams() != null ? request.getParams().size() : 0);

        SqlExecuteResponse response = sqlService.process(request.getSql(), request.getParams());
        return Result.success(response);
    }
}
