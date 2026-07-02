# ChatMemory 实现方案对比

## 概述

ChatMemory（对话记忆）用于在服务端维护 AI 对话的历史消息，使 AI 能"记住"之前的对话内容。本文档对比两种实现方式。

---

## 方案一：本地自定义实现（已删除）

### 结构

```
自定义接口                         自定义实现                       Service
─────────                        ──────────                     ──────────
ChatMemory (interface)           InMemoryChatMemory               AiChatServiceImpl
  │                                ├── ConcurrentHashMap            ├── 依赖自定义 ChatMemory
  │  add(convId, msgs)              ├── 30分钟过期                   ├── 手动类型转换
  │  get(convId, lastN)             ├── 20条截断                     └── ChatMessage ↔ Message
  └── clear(convId)                 └── 定时线程清理
```

### 代码量

| 文件 | 行数 | 说明 |
|------|:----:|------|
| `ChatMemory.java`（接口） | ~30 | 定义 `add()`、`get()`、`clear()` |
| `InMemoryChatMemory.java`（实现） | ~80 | ConcurrentHashMap + 过期清理 + 截断 |
| `AiChatServiceImpl` 适配代码 | ~15 | `convertHistory()` 转换类型 |

### 核心代码

```java
// 接口
public interface ChatMemory {
    void add(String conversationId, List<ChatMessage> messages);
    List<ChatMessage> get(String conversationId, int lastN);
    void clear(String conversationId);
}

// 实现（简化）
@Component
public class InMemoryChatMemory implements ChatMemory {
    private final Map<String, ConversationMemory> store = new ConcurrentHashMap<>();

    public void add(String convId, List<ChatMessage> msgs) {
        store.computeIfAbsent(convId, k -> new ConversationMemory())
            .messages.addAll(msgs);
    }
}

// Service 中使用 - 需要类型转换
List<ChatMessage> history = chatMemory.get(conversationId, -1);
List<Message> messages = history.stream()
    .map(m -> {
        if ("assistant".equals(m.getRole()))
            return new AssistantMessage(m.getContent());
        return new UserMessage(m.getContent());
    })
    .toList();
```

### 优缺点

| 优点 | 缺点 |
|------|------|
| 理解底层原理 | 需要自己维护接口和实现 |
| 完全可控（过期策略等） | 消息类型不兼容，需要转换 |
| 无外部依赖 | 扩展 Redis/DB 需自己实现 |

---

## 方案二：Spring AI `MessageWindowChatMemory`（当前使用）

### 结构

```
Spring AI 接口                    Spring AI 实现                   Service
─────────────                    ──────────────                  ──────────
ChatMemory (interface)           MessageWindowChatMemory          AiChatServiceImpl
  │                                ├── ChatMemoryRepository         ├── 直接注入 ChatMemory
  │  add(convId, msgs)              ├── maxMessages 窗口             ├── 原生 Message 类型
  │  get(convId)                    ├── builder 模式                 └── 无需转换
  └── clear(convId)                 └── 可换 RedisChatMemory
```

### 代码量

```java
// 全部代码：三行声明
@Bean
public ChatMemory chatMemory() {
    return MessageWindowChatMemory.builder()
            .maxMessages(20)
            .build();
}

// Service 中使用 - 直接使用，无需转换
List<Message> history = chatMemory.get(conversationId);  // 返回 Message
chatClient.prompt()
    .messages(history)
    .user(request.getMessage())
    .call()
    .content();

// 存入时也直接存 Message
chatMemory.add(conversationId, List.of(
    new UserMessage("你好"),
    new AssistantMessage("我是助手")
));
```

### 优缺点

| 优点 | 缺点 |
|------|------|
| 三行配置即可使用 | 无内置过期清理（需自己扩展） |
| 消息类型天然兼容 ChatClient | Builder 模式可定制性不如手写灵活 |
| 内置 `ChatMemoryRepository` 可对接 Redis/JDBC | |
| 官方维护，跟随版本升级 | |

---

## 对比总结

| 对比维度 | 本地自定义实现 | Spring AI `MessageWindowChatMemory` |
|----------|--------------|-----------------------------------|
| **代码量** | ~125 行（接口 + 实现 + 转换） | 3 行声明 |
| **存储结构** | `ConcurrentHashMap` | `ChatMemoryRepository`（可插拔） |
| **消息截断** | 满 20 条删最早 | 满 20 条删最早（一致） |
| **过期清理** | ✅ 内置 30 分钟无活动清理 | ❌ 无内置（需自实现） |
| **消息类型** | 自定义 `ChatMessage(role, content)` | Spring AI `Message`（UserMessage/AssistantMessage） |
| **类型转换** | ❌ 需要 `ChatMessage ↔ Message` | ✅ 原生兼容，无需转换 |
| **扩展性** | 需自己实现 Redis/DB | 内置 `RedisChatMemoryRepository`、`JdbcChatMemoryRepository` |
| **依赖** | 无 | Spring AI `spring-ai-model` |

## 最终建议

- **小项目/学习目的**：自定义实现更灵活，能理解底层原理
- **生产项目/已有 Spring AI**：直接用 Spring AI 内置实现，省去维护成本

当前项目已从自定义实现**迁移到 Spring AI `MessageWindowChatMemory`**，原因：

1. 消息类型原生兼容 `ChatClient`，省去所有转换代码
2. 三行配置即可使用，无需维护接口和实现类
3. 未来可无缝切换为 `RedisChatMemoryRepository` 实现持久化
