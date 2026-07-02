<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getBlogDetail, createBlog, updateBlog } from '../../api'
import type { BlogForm as BlogFormType } from '../../types'

const router = useRouter()
const route = useRoute()
const isEdit = !!route.params.id
const loading = ref(false)
const submitting = ref(false)
const error = ref('')

const form = ref<BlogFormType>({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  category: '',
  tags: '',
  status: 1,
})

onMounted(async () => {
  if (isEdit) {
    loading.value = true
    try {
      const res = await getBlogDetail(Number(route.params.id))
      const b = res.data.data
      form.value = {
        title: b.title,
        summary: b.summary || '',
        content: b.content || '',
        coverImage: b.coverImage || '',
        category: b.category || '',
        tags: b.tags || '',
        status: 1,
      }
    } catch {
      error.value = '加载文章失败'
    } finally {
      loading.value = false
    }
  }
})

async function handleSubmit() {
  if (!form.value.title.trim()) {
    error.value = '文章标题不能为空'
    return
  }
  if (!form.value.content.trim()) {
    error.value = '文章内容不能为空'
    return
  }
  submitting.value = true
  error.value = ''
  try {
    if (isEdit) {
      await updateBlog(Number(route.params.id), form.value)
    } else {
      await createBlog(form.value)
    }
    router.push('/admin/blogs')
  } catch (e: any) {
    error.value = e.response?.data?.message || '保存失败'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="form-page">
    <div class="page-header">
      <h1>{{ isEdit ? '编辑文章' : '新建文章' }}</h1>
      <button class="btn-secondary" @click="router.push('/admin/blogs')">← 返回</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <form v-else class="form-card" @submit.prevent="handleSubmit">
      <div class="field full">
        <label>文章标题 <span class="required">*</span></label>
        <input v-model="form.title" placeholder="请输入文章标题" />
      </div>

      <div class="field full">
        <label>摘要</label>
        <input v-model="form.summary" placeholder="文章摘要" />
      </div>

      <div class="form-row">
        <div class="field">
          <label>分类</label>
          <input v-model="form.category" placeholder="如：Java、前端" />
        </div>
        <div class="field">
          <label>标签（逗号分隔）</label>
          <input v-model="form.tags" placeholder="Spring Boot, JPA, MySQL" />
        </div>
      </div>

      <div class="field full">
        <label>封面图 URL</label>
        <input v-model="form.coverImage" placeholder="https://..." />
      </div>

      <div class="field full">
        <label>内容 (Markdown) <span class="required">*</span></label>
        <textarea v-model="form.content" rows="16" placeholder="在此输入 Markdown 内容..."></textarea>
      </div>

      <p v-if="error" class="error">{{ error }}</p>

      <div class="form-actions">
        <button type="button" class="btn-secondary" @click="router.push('/admin/blogs')">取消</button>
        <button type="submit" class="btn-primary" :disabled="submitting">
          {{ submitting ? '保存中...' : (isEdit ? '保存修改' : '发布文章') }}
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.form-page { max-width: 800px; margin: 0 auto; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

h1 { color: #2c3e50; }

.btn-primary, .btn-secondary {
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  transition: opacity 0.2s;
}
.btn-primary { background: #3498db; color: #fff; }
.btn-secondary { background: #f0f0f0; color: #555; }
.btn-primary:hover, .btn-secondary:hover { opacity: 0.85; }
.btn-primary:disabled { opacity: 0.5; cursor: not-allowed; }

.form-card {
  background: #fff;
  border-radius: 14px;
  padding: 2rem;
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
}

.field { margin-bottom: 1rem; }
.field.full { width: 100%; }

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.field label {
  display: block;
  margin-bottom: 0.35rem;
  color: #555;
  font-size: 0.88rem;
  font-weight: 500;
}

.required { color: #e74c3c; }

.field input, .field textarea {
  width: 100%;
  padding: 0.6rem 0.8rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 0.9rem;
  box-sizing: border-box;
  outline: none;
  transition: border-color 0.2s;
  font-family: inherit;
}
.field input:focus, .field textarea:focus { border-color: #3498db; }
.field textarea { resize: vertical; }

.error { color: #e74c3c; font-size: 0.85rem; margin: 1rem 0; }

.form-actions {
  display: flex;
  gap: 0.8rem;
  justify-content: flex-end;
  margin-top: 1.5rem;
  padding-top: 1rem;
  border-top: 1px solid #eee;
}

.loading { padding: 3rem; color: #999; text-align: center; }
</style>
