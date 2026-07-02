package com.personal.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.personal.dto.ProjectStatisticsVO;
import com.personal.entity.Project;

import java.util.List;

public interface ProjectService extends IService<Project> {

    /**
     * 分页搜索项目
     *
     * @param keyword   关键词（匹配名称和描述）
     * @param techStack 技术栈过滤
     * @param status    状态过滤
     * @param featured  是否精选过滤
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    IPage<Project> searchProjects(String keyword, String techStack, Integer status, Boolean featured,
                                  int page, int size);

    /**
     * 获取项目统计数据
     */
    ProjectStatisticsVO getStatistics();

    /**
     * 批量导入项目
     *
     * @param projects 项目列表
     * @return 导入成功数
     */
    int batchImport(List<Project> projects);

    /**
     * 导出所有项目
     *
     * @return 项目列表
     */
    List<Project> exportAll();
}
