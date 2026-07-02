package com.personal.service.impl;

import com.personal.dto.ai.AiChatRequest;
import com.personal.dto.ai.AiChatResponse;
import com.personal.dto.ai.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * AI 聊天服务 —— 使用 Spring AI 官方 {@link ChatMemory} 维护对话历史。
 * <p>
 * {@link MessageWindowChatMemory} 是基于窗口的内存实现，
 * 可替换为 RedisChatMemory 或 JdbcChatMemory 实现持久化。
 * </p>
 */
@Slf4j
@Service
public class AiChatServiceImpl {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    /**
     * 注入 Spring AI 的 MessageWindowChatMemory（Bean 在 buildChatMemory 中定义）
     */
    public AiChatServiceImpl(ChatClient chatClient, ChatMemory chatMemory) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
    }

    /**
     * 声明 Spring AI ChatMemory Bean（窗口大小 20 条）
     */
    @Bean
    public static ChatMemory buildChatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();
    }

    /**
     * 处理一次 AI 对话请求（服务端记忆模式）
     */
    public AiChatResponse chat(AiChatRequest request) {
        // 1. 分配/获取会话 ID
        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString().substring(0, 8);
        }

        // 2. 从 Spring AI ChatMemory 获取历史（直接返回 Message 列表）
        List<Message> history = chatMemory.get(conversationId);

        // 3. 调用 ChatClient，自动处理工具调用循环
        String reply = chatClient.prompt()
                .messages(history)
                .user(request.getMessage())
                .call()
                .content();

        // 4. 保存到 Spring AI ChatMemory（直接存 Spring AI Message 对象）
        List<Message> newMessages = new ArrayList<>();
        newMessages.add(new UserMessage(request.getMessage()));
        newMessages.add(new AssistantMessage(reply != null ? reply : ""));
        chatMemory.add(conversationId, newMessages);

        // 5. 返回（将 Spring AI Message 转为自定义 ChatMessage）
        List<Message> updatedHistory = chatMemory.get(conversationId);
        List<ChatMessage> result = updatedHistory.stream()
                .map(m -> new ChatMessage(
                        m instanceof AssistantMessage ? "assistant" : "user",
                        m.getText()))
                .toList();
        return new AiChatResponse(conversationId, reply != null ? reply : "", result);
    }
}
