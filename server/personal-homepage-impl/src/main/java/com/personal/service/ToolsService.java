package com.personal.service;

import com.personal.dto.tools.ExcelExtractResponse;
import com.personal.dto.tools.TimestampResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 工具服务接口 —— 文档转换、时间戳、Excel 提取
 */
public interface ToolsService {

    /**
     * 时间戳转换（双向）
     *
     * @param value  时间戳值（毫秒/秒）或日期字符串
     * @param type   转换方向：timestamp_to_date | date_to_timestamp
     * @param format 日期输出格式（可选），如 yyyy/MM/dd，默认 yyyy-MM-dd HH:mm:ss
     */
    TimestampResponse convertTimestamp(String value, String type, String format);

    /**
     * MD 文档格式转换
     *
     * @param file         上传的 .md 文件
     * @param targetFormat 目标格式：docx | pdf | pptx
     * @return 转换后的文件字节数组
     */
    byte[] convertDocument(MultipartFile file, String targetFormat) throws IOException;

    /**
     * MD 文档格式转换（字节数组方式，供 AI 工具内部调用）
     */
    byte[] convertDocumentBytes(byte[] content, String originalName, String targetFormat) throws IOException;

    /**
     * Excel 数据提取
     *
     * @param file        上传的 .xlsx 文件
     * @param sheetName   sheet 名称（可选）
     * @param columns     列字母：A,B,C
     * @param rowRange    行范围：1-10（可选）
     * @param template    格式模板：{{A}}-{{B}}
     * @return 提取结果
     */
    ExcelExtractResponse extractExcel(MultipartFile file, String sheetName,
                                      String columns, String rowRange,
                                      String template) throws IOException;

    /**
     * Excel 数据提取（字节数组方式，供 AI 工具内部调用）
     */
    ExcelExtractResponse extractExcelBytes(byte[] content, String originalName,
                                           String sheetName, String columns,
                                           String rowRange, String template) throws IOException;
}
