package com.personal.dto.tools;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 时间戳转换响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimestampResponse {
    /** 原始输入值（未转换前） */
    private String originalValue;

    /** 检测到的时间戳单位：second / millisecond */
    private String unit;

    /** 转换后的日期时间（按指定格式） */
    private String date;

    /** ISO 8601 格式 */
    private String iso;

    /** 对应的毫秒级时间戳 */
    private Long timestampMs;

    /** 对应的秒级时间戳 */
    private Long timestampSec;
}
