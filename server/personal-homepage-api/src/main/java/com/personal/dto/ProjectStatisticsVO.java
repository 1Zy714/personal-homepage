package com.personal.dto;

import lombok.Data;

import java.util.List;

/**
 * 项目统计数据
 */
@Data
public class ProjectStatisticsVO {

    /** 项目总数 */
    private long totalProjects;

    /** 可见项目数 */
    private long visibleCount;

    /** 隐藏项目数 */
    private long hiddenCount;

    /** 精选项目数 */
    private long featuredCount;

    /** 总代码行数 */
    private long totalCodeLines;

    /** 技术栈分布 */
    private List<TechStackStat> techStackStats;

    @Data
    public static class TechStackStat {
        /** 技术栈名称 */
        private String techStack;
        /** 使用该技术的项目数 */
        private long count;
    }
}
