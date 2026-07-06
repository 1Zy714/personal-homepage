package com.personal.dto.tools;

import lombok.Data;

import java.util.List;

/**
 * Excel 提取响应
 */
@Data
public class ExcelExtractResponse {
    /** 提取的行数 */
    private int rows;

    /** 提取的列字母列表 */
    private List<String> columns;

    /** 按 formatTemplate 格式化后的字符串列表 */
    private List<String> result;

    /** 原始行列数据（第一行为表头） */
    private List<List<String>> raw;
}
