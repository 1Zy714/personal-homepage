package com.personal.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personal.dto.ProjectStatisticsVO;
import com.personal.entity.Blog;
import com.personal.entity.Project;
import com.personal.entity.User;
import com.personal.service.BlogService;
import com.personal.service.ProjectService;
import com.personal.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 工具执行器 —— 注册为 Spring AI @Tool 方法。
 * Spring AI 自动为每个方法生成 JSON Schema，并在 AI 请求工具调用时自动调度执行。
 */
@Component
public class AiToolExecutor {

    private static final Logger log = LoggerFactory.getLogger(AiToolExecutor.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private final BlogService blogService;
    private final ProjectService projectService;
    private final UserService userService;

    public AiToolExecutor(BlogService blogService, ProjectService projectService, UserService userService) {
        this.blogService = blogService;
        this.projectService = projectService;
        this.userService = userService;
    }

    @Tool(description = "搜索博客文章，可按关键词、分类查找")
    public String searchBlogs(
            @ToolParam(description = "搜索关键词（匹配标题、摘要、标签）") String keyword,
            @ToolParam(description = "按分类筛选（例如：Java、前端、后端）") String category,
            @ToolParam(description = "页码，默认 1") Integer page,
            @ToolParam(description = "每页条数，默认 5") Integer size) {
        log.info("工具: searchBlogs, keyword={}, category={}", keyword, category);

        int p = page != null ? page : 1;
        int s = size != null ? size : 5;

        var result = blogService.getPublishedPage(p, s, category);

        List<Map<String, Object>> blogList = result.getRecords().stream()
                .filter(b -> keyword == null || keyword.isBlank()
                        || (b.getTitle() != null && b.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                        || (b.getSummary() != null && b.getSummary().toLowerCase().contains(keyword.toLowerCase()))
                        || (b.getTags() != null && b.getTags().toLowerCase().contains(keyword.toLowerCase())))
                .map(b -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", b.getId());
                    m.put("title", b.getTitle());
                    m.put("summary", b.getSummary());
                    m.put("category", b.getCategory());
                    m.put("tags", b.getTags());
                    m.put("viewCount", b.getViewCount());
                    m.put("createdAt", b.getCreatedAt() != null ? b.getCreatedAt().toString() : null);
                    return m;
                }).toList();

        try {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("total", result.getTotal());
            resultMap.put("page", result.getCurrent());
            resultMap.put("records", blogList);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resultMap);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "获取某篇博客文章的完整内容")
    public String getBlogDetail(@ToolParam(description = "文章 ID") Long id) {
        log.info("工具: getBlogDetail, id={}", id);

        if (id == null) {
            return "{\"error\": \"缺少参数: id\"}";
        }
        Blog blog = blogService.getByIdWithCache(id);
        if (blog == null) {
            return "{\"error\": \"文章不存在\"}";
        }
        blogService.incrementViewCount(id);

        try {
            Map<String, Object> m = new HashMap<>();
            m.put("id", blog.getId());
            m.put("title", blog.getTitle());
            m.put("content", blog.getContent());
            m.put("category", blog.getCategory());
            m.put("tags", blog.getTags());
            m.put("createdAt", blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(m);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "查看项目列表，可按技术栈筛选或只看精选项目")
    public String listProjects(
            @ToolParam(description = "按技术栈筛选（例如：Spring Boot、Vue、React）") String techStack,
            @ToolParam(description = "是否只显示精选项目") Boolean featured) {
        log.info("工具: listProjects, techStack={}, featured={}", techStack, featured);

        var result = projectService.searchProjects(null, techStack, 1, featured, 1, 100);

        List<Map<String, Object>> projectList = result.getRecords().stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("name", p.getName());
            m.put("description", p.getDescription());
            m.put("techStack", p.getTechStack());
            m.put("demoUrl", p.getDemoUrl());
            m.put("githubUrl", p.getGithubUrl());
            m.put("featured", p.getFeatured());
            m.put("codeLines", p.getCodeLines());
            return m;
        }).toList();

        try {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("total", result.getTotal());
            resultMap.put("records", projectList);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resultMap);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "获取项目统计数据，包括项目总数、技术栈分布等")
    public String getProjectStats() {
        log.info("工具: getProjectStats");
        try {
            ProjectStatisticsVO stats = projectService.getStatistics();
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(stats);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "获取博主的个人简介信息")
    public String getProfile() {
        log.info("工具: getProfile");
        User user = userService.getProfile();
        if (user == null) {
            return "{\"error\": \"未找到个人信息\"}";
        }
        try {
            Map<String, Object> m = new HashMap<>();
            m.put("nickname", user.getNickname());
            m.put("bio", user.getBio());
            m.put("email", user.getEmail());
            m.put("avatar", user.getAvatar());
            m.put("socialLinks", user.getSocialLinks());
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(m);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }
}
