package com.personal.service;

import com.personal.dto.ai.ChatMessage;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 对话记忆服务 —— 在服务端维护每个会话的历史消息。
 * 使用内存 Map 存储，定时清理过期会话。
 */
@Service
public class ChatMemoryService {

    private static final Logger log = LoggerFactory.getLogger(ChatMemoryService.class);

    /** 每个会话最多保留的消息轮次 */
    private static final int MAX_HISTORY = 20;

    /** 会话过期时间（30 分钟无活动） */
    private static final long EXPIRE_MINUTES = 30;

    /** 会话存储器：conversationId → 带时间戳的消息列表 */
    private final Map<String, ConversationMemory> store = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // 每小时清理一次过期会话
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.HOURS);
    }

    /**
     * 获取会话历史
     */
    public List<ChatMessage> getHistory(String conversationId) {
        ConversationMemory memory = store.get(conversationId);
        if (memory == null) return new ArrayList<>();
        memory.lastAccess = System.currentTimeMillis();
        return new ArrayList<>(memory.messages);
    }

    /**
     * 追加新消息到会话
     */
    public void addMessages(String conversationId, List<ChatMessage> newMessages) {
        ConversationMemory memory = store.computeIfAbsent(
                conversationId, k -> new ConversationMemory());
        memory.lastAccess = System.currentTimeMillis();
        memory.messages.addAll(newMessages);

        // 截断过长的历史
        if (memory.messages.size() > MAX_HISTORY) {
            memory.messages = new ArrayList<>(
                    memory.messages.subList(memory.messages.size() - MAX_HISTORY, memory.messages.size()));
        }
    }

    /**
     * 追加单条消息到会话
     */
    public void addMessage(String conversationId, ChatMessage message) {
        addMessages(conversationId, List.of(message));
    }

    /**
     * 清除指定会话
     */
    public void clearConversation(String conversationId) {
        store.remove(conversationId);
        log.debug("清除会话: {}", conversationId);
    }

    /**
     * 清理过期会话
     */
    private void cleanup() {
        long now = System.currentTimeMillis();
        long expireMs = EXPIRE_MINUTES * 60 * 1000;
        int before = store.size();
        store.entrySet().removeIf(e -> now - e.getValue().lastAccess > expireMs);
        int removed = before - store.size();
        if (removed > 0) {
            log.debug("清理了 {} 个过期会话", removed);
        }
    }

    /**
     * 会话记忆体
     */
    private static class ConversationMemory {
        private List<ChatMessage> messages = new ArrayList<>();
        private long lastAccess = System.currentTimeMillis();
    }
}
