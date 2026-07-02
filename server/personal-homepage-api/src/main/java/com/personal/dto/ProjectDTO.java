package com.personal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectDTO {
    private Long id;

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String description;

    private String coverImage;

    private String techStack;

    private String demoUrl;

    private String githubUrl;

    private Integer sortOrder;

    private Integer status;

    private Long codeLines;

    private Boolean featured;
}