package com.personal.config;

import com.personal.service.ai.AiToolExecutor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 配置 —— 将 ChatClient 声明为 Spring Bean，
 * 由 Spring 管理其生命周期和依赖注入。
 */
@Configuration
public class AiConfig {

    private static final String SYSTEM_PROMPT = """
            你是一个个人博客网站的 AI 助手，可以帮助访客了解博主的信息。
            你可以通过以下工具查询数据：
            - search_blogs: 搜索博客文章（可按关键词、分类查找）
            - get_blog_detail: 获取某篇文章的完整内容
            - list_projects: 查看项目列表（可按技术栈筛选）
            - get_project_stats: 获取项目统计信息和技术栈分布
            - get_profile: 查看博主个人简介
            - convert_timestamp: 时间戳与日期互转，支持自定义格式（用户可直接在聊天中提问）
            - get_tools_guide: 获取工具箱使用指南（文件转换、Excel 提取等功能在 /tools 页面）

            对于时间戳转换需求（如 "将 1733049600000 转为日期"），
            直接使用 convert_timestamp 工具处理，无需让用户跳转到其他页面。

            对于文件转换（MD 转 Word/PDF/PPT）和 Excel 提取等功能，
            如果用户想使用这些功能，使用 get_tools_guide 告知用户到 /tools 页面操作。

            请根据用户的问题选择合适的工具来查询数据，然后用自然、友好的中文回答。
            如果用户的问题与网站内容无关，可以礼貌地告知你的能力范围。
            回答要简洁有条理，适当使用 Markdown 格式增强可读性。
            """;

    @Bean
    public ChatClient chatClient(ChatModel chatModel, AiToolExecutor toolExecutor) {
        return ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(toolExecutor)
                .build();
    }
}
