<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { sendAiMessage } from '../api'
import type { ChatMessage } from '../types'
import axios from 'axios'

const messages = ref<ChatMessage[]>([])
const conversationId = ref<string>('')
const input = ref('')
const loading = ref(false)
const error = ref('')
const chatContainer = ref<HTMLElement | null>(null)
const fileInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

// 欢迎消息
onMounted(() => {
  messages.value.push({
    role: 'assistant',
    content: '你好！我是博客 AI 助手，可以帮你了解博主的信息。你也可以上传文件让我处理：\n\n- 📝 **博客文章** — "有哪些关于 Java 的文章？"\n- 🚀 **项目作品** — "介绍一下你的项目"\n- ⏱️ **时间戳** — "将 1733049600000 转为日期"\n- 📄 **文件处理** — 上传 .md 文件，说"转为 Word"\n- 📊 **Excel 提取** — 上传 .xlsx 文件，说"提取 A,B 列"',
  })
})

async function handleSend() {
  const text = input.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  error.value = ''
  scrollToBottom()

  loading.value = true
  try {
    const res = await sendAiMessage({
      conversationId: conversationId.value || undefined,
      message: text,
    })
    const data = res.data.data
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

async function handleFileUpload(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  uploading.value = true
  error.value = ''

  try {
    // 1. 上传文件
    const formData = new FormData()
    formData.append('file', file)
    const uploadRes = await axios.post('/api/tools/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    const fileId = uploadRes.data.data?.fileId

    // 2. 将文件信息加入聊天
    const fileMsg = `[上传文件] ${file.name} (${(file.size / 1024).toFixed(1)} KB)\n文件ID: ${fileId}`
    messages.value.push({ role: 'user', content: fileMsg })

    // 3. 自动发送请求让 AI 处理
    const res = await sendAiMessage({
      conversationId: conversationId.value || undefined,
      message: `我上传了一个文件 ${file.name}，文件ID是 ${fileId}，帮我看看能做什么。`,
    })
    const data = res.data.data
    if (data?.conversationId) {
      conversationId.value = data.conversationId
    }
    messages.value.push({ role: 'assistant', content: data?.reply || '文件已上传' })
  } catch (e: any) {
    const msg = e.response?.data?.message || e.message || '上传失败'
    error.value = msg
    messages.value.push({ role: 'assistant', content: '😅 文件上传失败: ' + msg })
  } finally {
    uploading.value = false
    scrollToBottom()
    if (fileInput.value) fileInput.value.value = ''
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
      <div ref="chatContainer" class="chat-messages">
        <div v-for="(msg, idx) in messages" :key="idx" class="message" :class="[msg.role === 'user' ? 'user-msg' : 'ai-msg']">
          <div class="avatar" :class="msg.role">
            {{ msg.role === 'user' ? '👤' : '🤖' }}
          </div>
          <div class="bubble">
            <div class="bubble-content" v-html="msg.content.replace(/\n/g, '<br>')"></div>
          </div>
        </div>

        <div v-if="loading || uploading" class="message ai-msg">
          <div class="avatar ai">🤖</div>
          <div class="bubble thinking">
            <span class="dot-pulse"></span>
            <span class="thinking-text">{{ uploading ? '上传中...' : 'AI 思考中...' }}</span>
          </div>
        </div>

        <div v-if="messages.length === 0" class="empty-state">
          <p>有什么想了解的？试试问我吧！</p>
        </div>
      </div>

      <div class="input-area">
        <input ref="fileInput" type="file" accept=".md,.xlsx,.xls,.txt" @change="handleFileUpload" style="display:none" />
        <button class="upload-btn" :disabled="loading || uploading" @click="fileInput?.click()" title="上传文件">
          📎
        </button>
        <textarea v-model="input" placeholder="输入你的问题..." :disabled="loading || uploading" @keydown="handleKeydown" rows="2"></textarea>
        <button class="send-btn" :disabled="loading || uploading || !input.trim()" @click="handleSend">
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

h1 { color: #2c3e50; margin-bottom: 0.5rem; }
.subtitle { color: #777; margin-bottom: 1.5rem; font-size: 0.95rem; }

.chat-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 520px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1.2rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message { display: flex; gap: 0.6rem; align-items: flex-start; max-width: 85%; }
.user-msg { align-self: flex-end; flex-direction: row-reverse; }
.ai-msg { align-self: flex-start; }

.avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 1rem; flex-shrink: 0;
}
.avatar.user { background: #3498db; }
.avatar.ai { background: #e8f4fd; }

.bubble {
  background: #f5f5f5; padding: 0.7rem 1rem; border-radius: 12px;
  text-align: left; font-size: 0.92rem; line-height: 1.6;
  color: #333; word-break: break-word;
}
.user-msg .bubble { background: #3498db; color: #fff; border-bottom-right-radius: 4px; }
.ai-msg .bubble { border-bottom-left-radius: 4px; }
.bubble-content :deep(br) { display: block; margin: 0.3em 0; }

.thinking { display: flex; align-items: center; gap: 0.5rem; }
.dot-pulse {
  width: 8px; height: 8px; background: #3498db;
  border-radius: 50%; animation: pulse 1.2s ease-in-out infinite;
}
@keyframes pulse {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}
.thinking-text { color: #999; font-size: 0.85rem; }

.empty-state { flex: 1; display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1rem; }

.input-area {
  display: flex; border-top: 1px solid #eee;
  padding: 0.8rem; gap: 0.5rem; background: #fafafa; align-items: flex-end;
}
.input-area textarea {
  flex: 1; border: 1px solid #ddd; border-radius: 10px;
  padding: 0.6rem 0.8rem; font-size: 0.92rem; font-family: inherit;
  resize: none; outline: none; transition: border-color 0.2s;
}
.input-area textarea:focus { border-color: #3498db; }
.input-area textarea:disabled { background: #f0f0f0; }

.upload-btn {
  background: #f0f0f0; border: 1px solid #ddd; border-radius: 10px;
  padding: 0.4rem 0.6rem; font-size: 1.2rem; cursor: pointer; transition: background 0.2s;
  height: fit-content; line-height: 1;
}
.upload-btn:hover:not(:disabled) { background: #e0e0e0; }
.upload-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.send-btn {
  align-self: flex-end; background: #3498db; color: #fff;
  border: none; border-radius: 10px; padding: 0.6rem 1.4rem;
  font-size: 0.92rem; cursor: pointer; transition: background 0.2s;
  white-space: nowrap; height: fit-content;
}
.send-btn:hover:not(:disabled) { background: #2980b9; }
.send-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.chat-messages::-webkit-scrollbar { width: 5px; }
.chat-messages::-webkit-scrollbar-thumb { background: #ddd; border-radius: 3px; }

@media (max-width: 600px) {
  .chat-card { height: 450px; }
  .message { max-width: 92%; }
}
</style>
