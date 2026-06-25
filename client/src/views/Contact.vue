<script setup lang="ts">
import { ref } from 'vue'
import { submitContact } from '../api'

const form = ref({ name: '', email: '', message: '' })
const submitting = ref(false)
const success = ref(false)
const error = ref('')

async function handleSubmit() {
  if (!form.value.name || !form.value.email || !form.value.message) {
    error.value = '请填写所有字段'
    return
  }
  submitting.value = true
  error.value = ''
  try {
    await submitContact(form.value)
    success.value = true
    form.value = { name: '', email: '', message: '' }
  } catch (e: any) {
    error.value = e.response?.data?.message || '提交失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="contact">
    <h1>联系我</h1>
    <p class="subtitle">有任何问题或合作意向，欢迎留言</p>

    <div v-if="success" class="success-msg">
      ✅ 留言已提交，感谢你的联系！
      <button @click="success = false">继续留言</button>
    </div>

    <form v-else class="form" @submit.prevent="handleSubmit">
      <div class="field">
        <label>姓名</label>
        <input v-model="form.name" type="text" placeholder="你的名字" />
      </div>
      <div class="field">
        <label>邮箱</label>
        <input v-model="form.email" type="email" placeholder="your@email.com" />
      </div>
      <div class="field">
        <label>留言内容</label>
        <textarea v-model="form.message" rows="5" placeholder="请输入留言..."></textarea>
      </div>
      <p v-if="error" class="error">{{ error }}</p>
      <button type="submit" class="submit-btn" :disabled="submitting">
        {{ submitting ? '提交中...' : '提交留言' }}
      </button>
    </form>
  </div>
</template>

<style scoped>
.contact {
  max-width: 600px;
  margin: 0 auto;
  text-align: center;
}

h1 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #777;
  margin-bottom: 2rem;
}

.form {
  text-align: left;
}

.field {
  margin-bottom: 1.2rem;
}

.field label {
  display: block;
  margin-bottom: 0.4rem;
  color: #555;
  font-weight: 500;
}

.field input,
.field textarea {
  width: 100%;
  padding: 0.7rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  box-sizing: border-box;
}

.field textarea {
  resize: vertical;
}

.error {
  color: #e74c3c;
  font-size: 0.9rem;
  margin-bottom: 1rem;
}

.submit-btn {
  width: 100%;
  background: #3498db;
  color: #fff;
  border: none;
  padding: 0.8rem;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}

.submit-btn:hover {
  background: #2980b9;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.success-msg {
  padding: 2rem;
  background: #d4edda;
  color: #155724;
  border-radius: 12px;
}

.success-msg button {
  margin-top: 1rem;
  background: #28a745;
  color: #fff;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
}
</style>