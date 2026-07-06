package com.personal.dto.tools;

import lombok.Data;

/**
 * 时间戳转换请求
 */
@Data
public class TimestampRequest {
    /** 时间戳值（毫秒或秒）或日期字符串 */
    private String value;

    /** 转换方向：timestamp_to_date | date_to_timestamp */
    private String type;

    /** 日期格式（可选），如 yyyy/MM/dd、MM-dd HH:mm，默认 yyyy-MM-dd HH:mm:ss */
    private String format;
}
