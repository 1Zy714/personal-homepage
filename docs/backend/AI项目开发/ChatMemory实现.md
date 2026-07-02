# 基于ConcurrentHashMap实现一个自动记录对话的ChatMemory
## 1.创建一个MemoryService


``` java
/**
 * 对话记忆服务 —— 在服务端维护每个会话的历史消息。
 * 使用内存 Map 存储，定时清理过期会话。
 */
@Service
public class ChatMemoryService{
...

/** 会话存储器：conversationId → 带时间戳的消息列表 */
    private final Map<String, ConversationMemory> store = new ConcurrentHashMap<>();

...

}
 
```
这个会话存储器存储对话记录,其中key是会话ID,value是会话记录。会话记录是一个列表,列表中的每个元素是一个消息对象,消息对象包含消息内容、发送方、时间戳等信息。
``` java 
   /**
     * 会话记忆体
     */
    private static class ConversationMemory {
        private List<ChatMessage> messages = new ArrayList<>();
        private long lastAccess = System.currentTimeMillis();
    }

```
会话记录中包含消息列表和最后访问时间。每次访问会话时，都会更新最后访问时间，以便在清理过期会话时进行判断。

我们需要定义一个定时处理器，定时清理过期会话。
``` java

 @PostConstruct
    public void init() {
        // 每小时清理一次过期会话
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.HOURS);
    }

```
- @PostConstruct — Spring 启动完这个 Bean 后自动执行
- newSingleThreadScheduledExecutor() — 创建一个后台线程，专门做定时任务
- scheduleAtFixedRate(任务, 首次延迟1小时, 间隔1小时) — 每小时执行一次清理

cleanup() 方法用于清理过期会话。
``` java
private void cleanup() {
    long now = System.currentTimeMillis();
    long expireMs = EXPIRE_MINUTES * 60 * 1000;  // 30 分钟 = 1,800,000 毫秒
    store.entrySet().removeIf(e ->                // 遍历所有会话
        now - e.getValue().lastAccess > expireMs); // 超过 30 分钟没活动的就删掉
}

```
满足条件的情况下,会从store当中删除会话记录防止占用过多内存。

## 2.在聊天服务当中引入会话记录
我们直接在ChatService使用Spring注入的方式,注入Memory服务即可：
``` java
@Service
public class AiChatServiceImpl {

    private final ChatClient chatClient;
    private final ChatMemoryService chatMemory;

       public AiChatServiceImpl(ChatClient chatClient, ChatMemoryService chatMemory) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
    }
}
```

在与AI交互时，我们先从Memory中获取该会话的记录，然后添加新的消息，并更新最后访问时间。
``` java
/**
     * 处理一次 AI 对话请求（服务端记忆模式）
     */
    public AiChatResponse chat(AiChatRequest request) {
        // 1. 分配/获取会话 ID
        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString().substring(0, 8);
        }

        // 2. 从服务端获取历史消息
        List<ChatMessage> history = chatMemory.getHistory(conversationId);

        // 3. 转换历史为 Spring AI Message 列表
        List<Message> messages = convertHistory(history);

        // 4. 调用 ChatClient，自动处理工具调用循环
        String reply = chatClient.prompt()
                .messages(messages)
                .user(request.getMessage())
                .call()
                .content();

        // 5. 保存到服务端记忆
        chatMemory.addMessage(conversationId, new ChatMessage("user", request.getMessage()));
        chatMemory.addMessage(conversationId, new ChatMessage("assistant", reply != null ? reply : ""));

        // 6. 返回（附带更新后的历史）
        List<ChatMessage> updatedHistory = chatMemory.getHistory(conversationId);
        return new AiChatResponse(conversationId, reply != null ? reply : "", updatedHistory);
    }
```
所以 messages 参数就是把"机器能记住的上下文"喂给 AI，让它看起来像有记忆一样。 没有这个拼接，每次请求都是"失忆"状态，AI 记不住任何之前的对话。    
