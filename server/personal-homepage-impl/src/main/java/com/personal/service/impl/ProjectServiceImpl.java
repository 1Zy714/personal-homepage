package com.personal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.dto.ProjectStatisticsVO;
import com.personal.entity.Project;
import com.personal.mapper.ProjectMapper;
import com.personal.service.ProjectService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    @Override
    public IPage<Project> searchProjects(String keyword, String techStack, Integer status, Boolean featured,
                                         int page, int size) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（名称或描述）
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(Project::getName, keyword)
                    .or()
                    .like(Project::getDescription, keyword));
        }

        // 技术栈过滤
        if (StringUtils.isNotBlank(techStack)) {
            wrapper.like(Project::getTechStack, techStack);
        }

        // 状态过滤
        if (status != null) {
            wrapper.eq(Project::getStatus, status);
        }

        // 精选过滤
        if (featured != null) {
            wrapper.eq(Project::getFeatured, featured);
        }

        // 按排序字段升序
        wrapper.orderByAsc(Project::getSortOrder);

        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public ProjectStatisticsVO getStatistics() {
        ProjectStatisticsVO stats = new ProjectStatisticsVO();

        // 查询所有项目
        List<Project> allProjects = list();

        // 总数
        stats.setTotalProjects(allProjects.size());

        // 按状态分组
        Map<Integer, Long> statusCount = allProjects.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus() != null ? p.getStatus() : 0,
                        Collectors.counting()
                ));
        stats.setVisibleCount(statusCount.getOrDefault(1, 0L));
        stats.setHiddenCount(statusCount.getOrDefault(0, 0L));

        // 精选数
        stats.setFeaturedCount(allProjects.stream()
                .filter(p -> Boolean.TRUE.equals(p.getFeatured()))
                .count());

        // 总代码行数
        stats.setTotalCodeLines(allProjects.stream()
                .filter(p -> p.getCodeLines() != null)
                .mapToLong(Project::getCodeLines)
                .sum());

        // 技术栈分布分析
        Map<String, Long> techStackCount = allProjects.stream()
                .filter(p -> StringUtils.isNotBlank(p.getTechStack()))
                .flatMap(p -> Arrays.stream(p.getTechStack().split("[,，/]")))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.groupingBy(
                        tech -> tech,
                        Collectors.counting()
                ));

        List<ProjectStatisticsVO.TechStackStat> techStats = techStackCount.entrySet().stream()
                .map(entry -> {
                    ProjectStatisticsVO.TechStackStat stat = new ProjectStatisticsVO.TechStackStat();
                    stat.setTechStack(entry.getKey());
                    stat.setCount(entry.getValue());
                    return stat;
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());
        stats.setTechStackStats(techStats);

        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchImport(List<Project> projects) {
        if (projects == null || projects.isEmpty()) {
            return 0;
        }

        int count = 0;
        for (Project project : projects) {
            if (StringUtils.isBlank(project.getName())) {
                continue;
            }

            if (project.getId() != null) {
                // 更新已有项目
                Project exist = getById(project.getId());
                if (exist != null) {
                    project.setCreatedAt(exist.getCreatedAt());
                    updateById(project);
                    count++;
                } else {
                    // ID 不存在则新增
                    project.setId(null);
                    save(project);
                    count++;
                }
            } else {
                // 新增
                save(project);
                count++;
            }
        }

        log.info("批量导入项目完成: {} 条", count);
        return count;
    }

    @Override
    public List<Project> exportAll() {
        return list(new LambdaQueryWrapper<Project>()
                .orderByAsc(Project::getSortOrder));
    }
}
