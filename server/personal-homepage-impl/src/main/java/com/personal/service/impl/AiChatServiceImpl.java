package com.personal.service.impl;

import com.personal.dto.ai.AiChatRequest;
import com.personal.dto.ai.AiChatResponse;
import com.personal.dto.ai.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI 聊天服务 —— 基于 Spring AI ChatClient 与 DeepSeek API 交互。
 * ChatClient 由 {@link com.personal.config.AiConfig} 注入，
 * 内置了系统提示词和 {@link com.personal.service.ai.AiToolExecutor} 工具注册。
 * Spring AI 自动处理消息构建、工具调用循环和函数执行调度。
 */
@Slf4j
@Service
public class AiChatServiceImpl {

    private static final int MAX_HISTORY = 20;

    private final ChatClient chatClient;

    public AiChatServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 处理一次 AI 对话请求
     */
    public AiChatResponse chat(AiChatRequest request) {
        List<ChatMessage> history = request.getHistory() != null
                ? new ArrayList<>(request.getHistory())
                : new ArrayList<>();

        // 1. 转换历史消息为 Spring AI Message 列表
        List<Message> messages = convertHistory(history);

        // 2. 调用 ChatClient，自动处理工具调用循环
        String reply = chatClient.prompt()
                .messages(messages)
                .user(request.getMessage())
                .call()
                .content();

        // 3. 更新历史
        history.add(new ChatMessage("user", request.getMessage()));
        history.add(new ChatMessage("assistant", reply != null ? reply : ""));

        // 限制历史长度
        if (history.size() > MAX_HISTORY) {
            history = new ArrayList<>(history.subList(history.size() - MAX_HISTORY, history.size()));
        }

        return new AiChatResponse(reply != null ? reply : "", history);
    }

    /**
     * 将自定义 ChatMessage 转换为 Spring AI Message 列表
     */
    private List<Message> convertHistory(List<ChatMessage> chatHistory) {
        if (chatHistory == null || chatHistory.isEmpty()) {
            return List.of();
        }
        return chatHistory.stream()
                .map(m -> {
                    if ("assistant".equals(m.getRole())) {
                        return new AssistantMessage(m.getContent());
                    }
                    return new UserMessage(m.getContent());
                })
                .collect(Collectors.toList());
    }
}
