package com.personal.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personal.dto.ProjectStatisticsVO;
import com.personal.dto.tools.ExcelExtractResponse;
import com.personal.dto.tools.TimestampResponse;
import com.personal.entity.Blog;
import com.personal.entity.Project;
import com.personal.entity.User;
import com.personal.service.BlogService;
import com.personal.service.ProjectService;
import com.personal.service.TempFileService;
import com.personal.service.ToolsService;
import com.personal.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 工具执行器 —— 注册为 Spring AI @Tool 方法。
 */
@Component
public class AiToolExecutor {

    private static final Logger log = LoggerFactory.getLogger(AiToolExecutor.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private final BlogService blogService;
    private final ProjectService projectService;
    private final UserService userService;
    private final ToolsService toolsService;
    private final TempFileService tempFileService;

    @Autowired
    public AiToolExecutor(BlogService blogService, ProjectService projectService,
                          UserService userService, ToolsService toolsService,
                          TempFileService tempFileService) {
        this.blogService = blogService;
        this.projectService = projectService;
        this.userService = userService;
        this.toolsService = toolsService;
        this.tempFileService = tempFileService;
    }

    // ==================== 原有工具 ====================

    @Tool(description = "搜索博客文章，可按关键词、分类查找")
    public String searchBlogs(
            @ToolParam(description = "搜索关键词（匹配标题、摘要、标签）") String keyword,
            @ToolParam(description = "按分类筛选（例如：Java、前端、后端）") String category,
            @ToolParam(description = "页码，默认 1") Integer page,
            @ToolParam(description = "每页条数，默认 5") Integer size) {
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
        if (id == null) return "{\"error\": \"缺少参数: id\"}";
        Blog blog = blogService.getByIdWithCache(id);
        if (blog == null) return "{\"error\": \"文章不存在\"}";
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
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(projectService.getStatistics());
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "获取博主的个人简介信息")
    public String getProfile() {
        User user = userService.getProfile();
        if (user == null) return "{\"error\": \"未找到个人信息\"}";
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

    // ==================== 工具集成 ====================

    @Tool(description = "时间戳转换：将时间戳转为日期，或将日期转为时间戳，也支持自定义日期格式")
    public String convertTimestamp(
            @ToolParam(description = "时间戳数值或日期字符串，如 1733049600000 或 2024-12-01 18:40:00") String value,
            @ToolParam(description = "转换方向：timestamp_to_date 或 date_to_timestamp") String type,
            @ToolParam(description = "日期格式（可选），如 yyyy/MM/dd，默认 yyyy-MM-dd HH:mm:ss") String format) {
        try {
            TimestampResponse resp = toolsService.convertTimestamp(value, type, format);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp);
        } catch (Exception e) {
            return "{\"error\": \"时间戳转换失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "将已上传的 Markdown 文件转为指定格式（docx/pdf/pptx），上传后通过 /api/tools/upload 接口获取 fileId")
    public String processDocument(
            @ToolParam(description = "上传文件后获得的 fileId") String fileId,
            @ToolParam(description = "目标格式：docx / pdf / pptx") String targetFormat) {
        log.info("工具: processDocument, fileId={}, format={}", fileId, targetFormat);
        try {
            byte[] content = tempFileService.read(fileId);
            String originalName = tempFileService.getOriginalName(fileId);
            byte[] result = toolsService.convertDocumentBytes(content, originalName, targetFormat);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("fileName", originalName.replaceAll("\\.md$", "") + "." + targetFormat);
            resp.put("fileSize", result.length);
            resp.put("hint", "文件大小为 " + (result.length / 1024) + " KB，已成功转换为 " + targetFormat + " 格式");
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp);
        } catch (Exception e) {
            return "{\"error\": \"文件处理失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "从已上传的 Excel 文件中提取指定行列数据，上传后通过 /api/tools/upload 接口获取 fileId")
    public String extractExcelData(
            @ToolParam(description = "上传文件后获得的 fileId") String fileId,
            @ToolParam(description = "要提取的列字母，逗号分隔：A,B,C") String includeColumns,
            @ToolParam(description = "行范围（可选），如 2-100") String rowRange,
            @ToolParam(description = "输出模板（可选），如 {{A}}-{{B}}") String formatTemplate) {
        log.info("工具: extractExcel, fileId={}, columns={}", fileId, includeColumns);
        try {
            byte[] content = tempFileService.read(fileId);
            String originalName = tempFileService.getOriginalName(fileId);
            ExcelExtractResponse result = toolsService.extractExcelBytes(
                    content, originalName, null, includeColumns, rowRange, formatTemplate);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("rows", result.getRows());
            resp.put("columns", result.getColumns());
            resp.put("totalRows", result.getRaw().size());
            resp.put("data", result.getResult());
            resp.put("preview", result.getResult().stream().limit(10).toList());
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp);
        } catch (Exception e) {
            return "{\"error\": \"Excel 提取失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "获取工具箱使用指南，了解有哪些工具可用以及如何使用文件转换和 Excel 提取功能")
    public String getToolsGuide() {
        return """
            本站提供以下工具，AI 可直接处理：

            1. ⏱ **时间戳转换** - 时间戳与日期互转，直接告诉 AI 即可

            2. 📄 **文档转换**（上传文件后 AI 直接处理）：
               - 先上传 .md 文件（通过页面上的上传按钮）
               - 告诉 AI "把这个文件转为 Word" 或 "转为 PDF"
               - AI 会自动调用工具处理

            3. 📊 **Excel 提取**（上传文件后 AI 直接处理）：
               - 先上传 .xlsx 文件
               - 告诉 AI "提取 A,B 列" 或 "把第2到10行提取出来"
               - AI 会自动调用工具处理

            **操作方式：** 在聊天输入框下方点击上传按钮，选择文件后发送消息即可。
            """;
    }
}
