# 基于SpringAI实现AI Application

## 1. 添加依赖


### 1.1 Spring-AI统一版本管理引入
我们需要使用到Spring提供的spring-ai.*所用到的类,可以使用统一版本管理pom

``` xml
<!-- server/pom.xml -->
<dependencyManagement>
    <dependencies>
        <!-- Spring AI BOM: 管理所有 spring-ai-* 模块的版本 -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>


```
使用BOM统一管理版本后，子模块引入时不再需要写入version

## 1.2 引入openAI模型和cahtClient
我们本次应用使用的基于openai的deepseek模型API，所以我们需要引入openai自动配置,而chatClient则用于构建AI请求
``` xml
<!-- personal-homepage-impl/pom.xml -->
<dependencies>
    <!-- 核心：OpenAI 自动配置（会自动创建 OpenAiChatModel Bean） -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-autoconfigure-model-openai</artifactId>
    </dependency>

    <!-- ChatClient API（构建 AI 请求的链式 API） -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-client-chat</artifactId>
    </dependency>
</dependencies>

```

### 1.2.1 配置ai相关配置项(application)

引入相关依赖后,我们需要配置使用的模型数据：
``` yml
spring:
  ai:
    openai:                          # 触发 OpenAiChatAutoConfiguration
      api-key: ${AI_API_KEY}         # DeepSeek 的 API Key
      base-url: https://api.deepseek.com  # ← 关键！指向 DeepSeek 不是 OpenAI
      chat:
        options:
          model: deepseek-v4-flash   # 指定 DeepSeek 的模型名
          temperature: 0.7

```

启动项目时,SpringBoot自动扫描此处配置的key,触发OpenAiChatConfiguration:
``` java

// 这是 Spring AI 内部源码，自动执行
@ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "openai")
@Configuration
public class OpenAiChatAutoConfiguration {

    @Bean
    public OpenAiChatModel openAiChatModel(
            OpenAiConnectionProperties connection,  // ← 绑定 spring.ai.openai.*
            OpenAiChatProperties chatProps) {       // ← 绑定 spring.ai.openai.chat.options.*

        // 1. 创建 HTTP 客户端（指向 https://api.deepseek.com）
        OpenAiApi api = new OpenAiApi(
            connection.getBaseUrl(),    // "https://api.deepseek.com"
            connection.getApiKey(),     // "sk-xxx"
            restClientBuilder,
            ...
        );

        // 2. 创建 ChatModel（封装了 API 调用逻辑）
        return OpenAiChatModel.builder()
            .openAiApi(api)
            .defaultOptions(chatProps.getOptions())  // model, temperature 等
            .toolCallingManager(toolCallingManager)  // 用于 @Tool 方法调度
            .retryTemplate(retryTemplate)            // 失败重试
            .build();
    }
}

```
执行完成后,Spring内部增加了管控的OpenAiChatModel的实现,我们可以直接在需要的地方自动注入这个model

### 1.2.2 创建ChatClient Bean
在创建了model后,我们需要为项目提供统一的client,如需要也可以手动创建,通过ChatClient的builder实现：
``` Java
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(
            ChatModel chatModel,           // ← 就是上面自动创建的 OpenAiChatModel
            AiToolExecutor toolExecutor) { // ← 你的 @Component，含 @Tool 方法

        return ChatClient.builder(chatModel)
                .defaultSystem("你是博客助手...")   // 系统提示词
                .defaultTools(toolExecutor)         // 注册工具方法
                .build();
    }
}
```
与cahtModel的创建类似,我们为chatClient配置一个@Bean实例,通过SpringBoot管理,在服务内其他地方可以直接自动注入。

ChatClient.builder()做了什么：
``` java
// 内部大致逻辑
public ChatClient build() {
    return new ChatClient(
        chatModel,              // 实际发 HTTP 请求的底层
        systemPrompt,           // 每次请求自动拼接
        toolCallbacks           // 从 toolExecutor 的 @Tool 方法解析出的回调列表
    );
}
```
解析@Tool的过程：
``` java
// Spring AI 扫描 AiToolExecutor 的所有方法，
// 找到带 @Tool 注解的，生成 ToolCallback：
ToolCallback searchBlogs = new ToolCallback() {
    String name = "searchBlogs";
    String description = "搜索博客文章，可按关键词、分类查找";

    // JSON Schema 自动从 Java 方法签名生成
    String inputSchema = """
        {
            "type": "object",
            "properties": {
                "keyword": { "type": "string", "description": "搜索关键词" },
                "category": { "type": "string", "description": "分类筛选" }
            }
        }
        """;

    String execute(Map<String, Object> args) {
        // 反射调用你的 @Tool 方法
        return toolExecutor.searchBlogs(
            (String) args.get("keyword"),
            (String) args.get("category")
        );
    }
};

```

## 1.3 Service层调用
``` java
@Service
public class AiChatServiceImpl {

    private final ChatClient chatClient;

    public AiChatServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public AiChatResponse chat(AiChatRequest request) {
        // 一行代码：发请求、处理工具循环、返回结果
        String reply = chatClient.prompt()
                .messages(convertHistory(history))   // 历史消息
                .user(request.getMessage())           // 用户输入
                .call()                               // 发 HTTP + 自动工具循环
                .content();                           // 取最终文本

        return new AiChatResponse(reply, history);
    }
}
```
我们在Service层,通过SpringBoot注入chatClient后,即可直接调用,最后通过call()方法发送请求并返回结果。

## 1.4 实际发起的HTTP请求
``` JSON
POST https://api.deepseek.com/v1/chat/completions
Authorization: Bearer sk-xxx
Content-Type: application/json

{
  "model": "deepseek-v4-flash",
  "messages": [
    {"role": "system", "content": "你是博客助手..."},
    {"role": "user", "content": "介绍项目"}
  ],
  "tools": [
    {
      "type": "function",
      "function": {
        "name": "searchBlogs",
        "description": "搜索博客文章",
        "parameters": {
          "type": "object",
          "properties": {
            "keyword": {"type": "string"}
          }
        }
      }
    }
  ],
  "temperature": 0.7
}

```

## 1.5 完整依赖链路图
``` plainText
启动时自动配置                      你定义的 Bean                     你的 Service
─────────────────                ───────────────                  ────────────

OpenAiChatAutoConfiguration
  │
  ├─→ @Bean OpenAiChatModel ─────→ AiConfig.chatClient(chatModel, toolExecutor)
  │                                     │
  │                                     ├─→ @Bean ChatClient
  │                                     │
AiToolExecutor (@Component) ────────────┘
  │
  ├─ @Tool searchBlogs()
  ├─ @Tool getBlogDetail()
  ├─ @Tool listProjects()
  └─ @Tool getProfile()
                                       │
                                       ▼
                               AiChatServiceImpl
                                 @Autowired ChatClient
                                 chatClient.prompt()
                                            .user(msg)
                                            .call()       ← 发 HTTP 到 DeepSeek
                                            .content()    ← 取文本回复

```

核心总结：Spring AI 帮你做了三件事：

自动配置：读配置 → 建 HTTP 客户端 → 创建 ChatModel
自动注册：扫描 @Tool → 生成 JSON Schema → 注入到请求
自动循环：检测 tool_calls → 执行方法 → 结果送回 AI → 直到 AI 回复文字

## 1.6 通过 RestTemplate 实现

两种实现方式对比：

| 环节 | 手写方式 | Spring AI |
|------|---------|-----------|
| 读取配置 | `@Value("${ai.api.base-url}")` 手写 | `spring.ai.openai.*` 自动绑定 |
| 创建 HTTP 客户端 | `new RestTemplate()` 手动设置超时 | `RestClient.Builder` 自动注入 |
| 构建请求 | `ObjectNode put` 一个个字段 | `ChatClient.prompt().user().call()` |
| 发 HTTP 请求 | `restTemplate.postForEntity(url, entity, String.class)` | 框架内部自动调用 |
| 响应的 JSON 解析 | `mapper.readTree(json).get("content").get(0).get("text")` | 自动反序列化为 Java 对象 |
| 检测工具调用 | 手动遍历 content 数组找 `tool_use` 块 | 框架自动检测 `tool_calls` |
| 工具调度循环 | 手写 `for` 循环 + 递归调用 `callApiWithTools()` | `ChatClient.call()` 内置 |
| 执行工具方法 | `switch-case` 手动分发 + 手动 `Map.get()` 取参数 | `@Tool` 注解 + JSON 自动反序列化 |
| 构造 `tool_result` | `ObjectNode` 手动拼装 | 框架自动构建 |
| 重试/容错 | 无 | 内置 `RetryTemplate` |

最累的部分是工具调用循环——你要自己判断 AI 返回的是"文字"还是"要调用工具"，然后手动执行工具、构造结果、再调一次 API，直到 AI 不再调用工具。Spring AI 的 `ChatClient.call()` 把这 50 行循环代码压缩成 1 行。