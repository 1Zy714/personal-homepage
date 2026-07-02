<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { sendAiMessage } from '../api'
import type { ChatMessage } from '../types'

const messages = ref<ChatMessage[]>([])
const conversationId = ref<string>('')
const input = ref('')
const loading = ref(false)
const error = ref('')
const chatContainer = ref<HTMLElement | null>(null)

// 欢迎消息
onMounted(() => {
  messages.value.push({
    role: 'assistant',
    content: '你好！我是博客 AI 助手，可以帮你了解博主的信息。你可以问：\n\n- 📝 **博客文章** — "有哪些关于 Java 的文章？"\n- 🚀 **项目作品** — "介绍一下你的项目"\n- 🛠️ **技术栈** — "你用了哪些技术？"\n- 👤 **关于我** — "介绍下博主"',
  })
})

async function handleSend() {
  const text = input.value.trim()
  if (!text || loading.value) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  error.value = ''
  scrollToBottom()

  // 发送请求
  loading.value = true
  try {
    // 携带会话 ID 实现多轮记忆（服务端自动维护历史）
    const res = await sendAiMessage({
      conversationId: conversationId.value || undefined,
      message: text,
    })
    const data = res.data.data
    // 保存服务端返回的会话 ID
    if (data?.conversationId) {
      conversationId.value = data.conversationId
    }
    const reply = data?.reply || '抱歉，暂时无法获取回答。'

    messages.value.push({ role: 'assistant', content: reply })
  } catch (e: any) {
    const msg = e.response?.data?.message || e.message || '请求失败，请稍后重试'
    error.value = msg
    messages.value.push({ role: 'assistant', content: '😅 ' + msg })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}
</script>

<template>
  <div class="ai-assistant">
    <h1>AI 智能查询</h1>
    <p class="subtitle">用自然语言提问，快速了解网站内容</p>

    <div class="chat-card">
      <!-- 消息列表 -->
      <div ref="chatContainer" class="chat-messages">
        <div
          v-for="(msg, idx) in messages"
          :key="idx"
          class="message"
          :class="[msg.role === 'user' ? 'user-msg' : 'ai-msg']"
        >
          <div class="avatar" :class="msg.role">
            {{ msg.role === 'user' ? '👤' : '🤖' }}
          </div>
          <div class="bubble">
            <div class="bubble-content" v-html="msg.content.replace(/\n/g, '<br>')"></div>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="message ai-msg">
          <div class="avatar ai">🤖</div>
          <div class="bubble thinking">
            <span class="dot-pulse"></span>
            <span class="thinking-text">AI 思考中...</span>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="messages.length === 0" class="empty-state">
          <p>有什么想了解的？试试问我吧！</p>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <textarea
          v-model="input"
          placeholder="输入你的问题..."
          :disabled="loading"
          @keydown="handleKeydown"
          rows="2"
        ></textarea>
        <button
          class="send-btn"
          :disabled="loading || !input.trim()"
          @click="handleSend"
        >
          {{ loading ? '...' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-assistant {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

h1 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #777;
  margin-bottom: 1.5rem;
  font-size: 0.95rem;
}

/* 聊天卡片 */
.chat-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 520px;
}

/* 消息列表 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1.2rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message {
  display: flex;
  gap: 0.6rem;
  align-items: flex-start;
  max-width: 85%;
}

.user-msg {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.ai-msg {
  align-self: flex-start;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  flex-shrink: 0;
}

.avatar.user {
  background: #3498db;
}

.avatar.ai {
  background: #e8f4fd;
}

.bubble {
  background: #f5f5f5;
  padding: 0.7rem 1rem;
  border-radius: 12px;
  text-align: left;
  font-size: 0.92rem;
  line-height: 1.6;
  color: #333;
  word-break: break-word;
}

.user-msg .bubble {
  background: #3498db;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.ai-msg .bubble {
  border-bottom-left-radius: 4px;
}

.bubble-content :deep(br) {
  display: block;
  margin: 0.3em 0;
}

/* 思考中动画 */
.thinking {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.dot-pulse {
  width: 8px;
  height: 8px;
  background: #3498db;
  border-radius: 50%;
  animation: pulse 1.2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

.thinking-text {
  color: #999;
  font-size: 0.85rem;
}

/* 空状态 */
.empty-state {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ccc;
  font-size: 1rem;
}

/* 输入区域 */
.input-area {
  display: flex;
  border-top: 1px solid #eee;
  padding: 0.8rem;
  gap: 0.6rem;
  background: #fafafa;
}

.input-area textarea {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 10px;
  padding: 0.6rem 0.8rem;
  font-size: 0.92rem;
  font-family: inherit;
  resize: none;
  outline: none;
  transition: border-color 0.2s;
}

.input-area textarea:focus {
  border-color: #3498db;
}

.input-area textarea:disabled {
  background: #f0f0f0;
}

.send-btn {
  align-self: flex-end;
  background: #3498db;
  color: #fff;
  border: none;
  border-radius: 10px;
  padding: 0.6rem 1.4rem;
  font-size: 0.92rem;
  cursor: pointer;
  transition: background 0.2s;
  white-space: nowrap;
  height: fit-content;
}

.send-btn:hover:not(:disabled) {
  background: #2980b9;
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 5px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 3px;
}

/* 响应式 */
@media (max-width: 600px) {
  .chat-card {
    height: 450px;
  }

  .message {
    max-width: 92%;
  }
}
</style>
