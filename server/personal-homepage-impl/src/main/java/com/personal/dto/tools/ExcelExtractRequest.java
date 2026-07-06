package com.personal.dto.tools;

import lombok.Data;

import java.util.List;

/**
 * Excel 提取请求
 */
@Data
public class ExcelExtractRequest {
    /** sheet 名称（可选，默认第一个） */
    private String sheetName;

    /** 要提取的列字母，逗号分隔：A,B,C */
    private String includeColumns;

    /** 行范围：1-10（可选，默认全部） */
    private String rowRange;

    /** 格式模板：{{A}}-{{B}}: {{C}} */
    private String formatTemplate;
}
