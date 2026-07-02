package com.personal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.personal.common.Result;
import com.personal.dto.ProjectDTO;
import com.personal.dto.ProjectStatisticsVO;
import com.personal.entity.Project;
import com.personal.service.ProjectService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // ==================== CRUD ====================

    /**
     * 获取可见项目列表（前台展示用）
     */
    @GetMapping
    public Result<List<Project>> list() {
        List<Project> list = projectService.list(new LambdaQueryWrapper<Project>()
                .eq(Project::getStatus, 1)
                .orderByAsc(Project::getSortOrder));
        return Result.success(list);
    }

    /**
     * 获取单个项目详情
     */
    @GetMapping("/{id}")
    public Result<Project> getById(@PathVariable Long id) {
        Project project = projectService.getById(id);
        if (project == null) {
            return Result.error(404, "项目不存在");
        }
        return Result.success(project);
    }

    /**
     * 新增项目
     */
    @PostMapping
    public Result<Project> create(@Valid @RequestBody ProjectDTO dto) {
        Project project = new Project();
        BeanUtils.copyProperties(dto, project);
        projectService.save(project);
        return Result.success(project);
    }

    /**
     * 更新项目
     */
    @PutMapping("/{id}")
    public Result<Project> update(@PathVariable Long id, @Valid @RequestBody ProjectDTO dto) {
        Project project = projectService.getById(id);
        if (project == null) {
            return Result.error(404, "项目不存在");
        }
        BeanUtils.copyProperties(dto, project);
        project.setId(id);
        projectService.updateById(project);
        return Result.success(project);
    }

    /**
     * 删除项目
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectService.removeById(id);
        return Result.success();
    }

    // ==================== 分页查询 ====================

    /**
     * 分页搜索项目（管理后台用）
     *
     * @param page      页码
     * @param size      每页条数
     * @param keyword   关键词（名称/描述）
     * @param techStack 技术栈
     * @param status    状态
     * @param featured  是否精选
     */
    @GetMapping("/page")
    public Result<IPage<Project>> search(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String techStack,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean featured) {
        IPage<Project> result = projectService.searchProjects(keyword, techStack, status, featured, page, size);
        return Result.success(result);
    }

    // ==================== 统计 ====================

    /**
     * 获取项目统计数据
     */
    @GetMapping("/stats")
    public Result<ProjectStatisticsVO> stats() {
        return Result.success(projectService.getStatistics());
    }

    // ==================== 导入导出 ====================

    /**
     * 导出项目（JSON 格式）
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportProjects() {
        List<Project> projects = projectService.exportAll();
        String json;
        try {
            json = new com.fasterxml.jackson.databind.ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(projects);
        } catch (IOException e) {
            log.error("导出项目序列化失败", e);
            return ResponseEntity.internalServerError().build();
        }

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"projects-export.json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(bytes);
    }

    /**
     * 导入项目（JSON 格式）
     */
    @PostMapping("/import")
    public Result<String> importProjects(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "上传文件为空");
        }

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

            List<Project> projects = mapper.readValue(content,
                    mapper.getTypeFactory().constructCollectionType(List.class, Project.class));

            if (projects.isEmpty()) {
                return Result.error(400, "文件中没有有效数据");
            }

            int count = projectService.batchImport(projects);
            return Result.success("成功导入 " + count + " 条项目记录");
        } catch (IOException e) {
            log.error("导入项目解析失败", e);
            return Result.error(400, "文件解析失败: " + e.getMessage());
        }
    }
}
