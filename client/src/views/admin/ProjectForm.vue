<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProjectDetail, createProject, updateProject } from '../../api'
import type { ProjectForm as ProjectFormType } from '../../types'

const router = useRouter()
const route = useRoute()
const isEdit = !!route.params.id
const loading = ref(false)
const submitting = ref(false)
const error = ref('')

const form = ref<ProjectFormType>({
  name: '',
  description: '',
  coverImage: '',
  techStack: '',
  demoUrl: '',
  githubUrl: '',
  sortOrder: 0,
  status: 1,
  codeLines: 0,
  featured: false,
})

onMounted(async () => {
  if (isEdit) {
    loading.value = true
    try {
      const res = await getProjectDetail(Number(route.params.id))
      const p = res.data.data
      form.value = {
        name: p.name,
        description: p.description || '',
        coverImage: p.coverImage || '',
        techStack: p.techStack || '',
        demoUrl: p.demoUrl || '',
        githubUrl: p.githubUrl || '',
        sortOrder: p.sortOrder ?? 0,
        status: p.status ?? 1,
        codeLines: p.codeLines ?? 0,
        featured: p.featured ?? false,
      }
    } catch {
      error.value = '加载项目失败'
    } finally {
      loading.value = false
    }
  }
})

async function handleSubmit() {
  if (!form.value.name.trim()) {
    error.value = '项目名称不能为空'
    return
  }
  submitting.value = true
  error.value = ''
  try {
    if (isEdit) {
      await updateProject(Number(route.params.id), form.value)
    } else {
      await createProject(form.value)
    }
    router.push('/admin/projects')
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
      <h1>{{ isEdit ? '编辑项目' : '新建项目' }}</h1>
      <button class="btn-secondary" @click="router.push('/admin/projects')">← 返回</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <form v-else class="form-card" @submit.prevent="handleSubmit">
      <div class="form-grid">
        <div class="field full">
          <label>项目名称 <span class="required">*</span></label>
          <input v-model="form.name" placeholder="项目名称" />
        </div>

        <div class="field full">
          <label>项目描述</label>
          <textarea v-model="form.description" rows="3" placeholder="项目描述"></textarea>
        </div>

        <div class="field">
          <label>技术栈</label>
          <input v-model="form.techStack" placeholder="Spring Boot, Vue, MySQL" />
        </div>

        <div class="field">
          <label>排序权重</label>
          <input v-model.number="form.sortOrder" type="number" placeholder="0" />
        </div>

        <div class="field">
          <label>演示链接</label>
          <input v-model="form.demoUrl" placeholder="https://..." />
        </div>

        <div class="field">
          <label>GitHub 链接</label>
          <input v-model="form.githubUrl" placeholder="https://github.com/..." />
        </div>

        <div class="field">
          <label>封面图 URL</label>
          <input v-model="form.coverImage" placeholder="https://..." />
        </div>

        <div class="field">
          <label>代码行数</label>
          <input v-model.number="form.codeLines" type="number" placeholder="0" />
        </div>

        <div class="field checkbox-field">
          <label class="checkbox-label">
            <input v-model="form.featured" type="checkbox" />
            <span>精选项目 ⭐</span>
          </label>
        </div>

        <div class="field checkbox-field">
          <label class="checkbox-label">
            <input v-model="form.status" type="checkbox" :true-value="1" :false-value="0" />
            <span>可见</span>
          </label>
        </div>
      </div>

      <p v-if="error" class="error">{{ error }}</p>

      <div class="form-actions">
        <button type="button" class="btn-secondary" @click="router.push('/admin/projects')">取消</button>
        <button type="submit" class="btn-primary" :disabled="submitting">
          {{ submitting ? '保存中...' : (isEdit ? '保存修改' : '创建项目') }}
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.form-page {
  max-width: 720px;
  margin: 0 auto;
}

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

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.field.full { grid-column: 1 / -1; }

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

.checkbox-field {
  display: flex;
  align-items: center;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  font-size: 0.9rem;
  color: #555;
}

.checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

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
