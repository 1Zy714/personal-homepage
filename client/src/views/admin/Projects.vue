<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { searchProjects, deleteProject } from '../../api'
import type { Project, ProjectQuery } from '../../types'

const router = useRouter()
const projects = ref<Project[]>([])
const loading = ref(true)
const query = ref<ProjectQuery>({ page: 1, size: 20 })
const total = ref(0)

async function fetchData() {
  loading.value = true
  try {
    const res = await searchProjects(query.value)
    projects.value = res.data.data?.records || []
    total.value = res.data.data?.total || 0
  } catch {
    console.error('加载项目失败')
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

async function handleDelete(id: number, name: string) {
  if (!confirm(`确定删除项目「${name}」？此操作不可恢复。`)) return
  try {
    await deleteProject(id)
    fetchData()
  } catch {
    alert('删除失败')
  }
}

function editProject(id: number) {
  router.push(`/admin/projects/${id}/edit`)
}
</script>

<template>
  <div class="admin-page">
    <div class="page-header">
      <div>
        <h1>项目管理</h1>
        <p class="subtitle">共 {{ total }} 个项目</p>
      </div>
      <div class="header-actions">
        <button class="btn-secondary" @click="router.push('/admin')">← 返回</button>
        <button class="btn-primary" @click="router.push('/admin/projects/new')">+ 新建项目</button>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="projects.length === 0" class="empty">
      <p>暂无项目</p>
    </div>

    <div v-else class="table-wrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>技术栈</th>
            <th>排序</th>
            <th>状态</th>
            <th>精选</th>
            <th>代码行数</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in projects" :key="p.id">
            <td>{{ p.id }}</td>
            <td class="cell-name">{{ p.name }}</td>
            <td>
              <span class="tech-tag" v-for="t in (p.techStack || '').split(',').filter(Boolean)" :key="t">
                {{ t.trim() }}
              </span>
              <span v-if="!p.techStack" class="muted">-</span>
            </td>
            <td>{{ p.sortOrder ?? 0 }}</td>
            <td>
              <span class="badge" :class="p.status === 1 ? 'green' : 'gray'">
                {{ p.status === 1 ? '可见' : '隐藏' }}
              </span>
            </td>
            <td>
              <span v-if="p.featured" class="badge yellow">⭐ 是</span>
              <span v-else class="muted">否</span>
            </td>
            <td>{{ (p.codeLines ?? 0).toLocaleString() }}</td>
            <td class="cell-actions">
              <button class="action-btn edit" @click="editProject(p.id)">编辑</button>
              <button class="action-btn delete" @click="handleDelete(p.id, p.name)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.admin-page {
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

h1 { color: #2c3e50; margin-bottom: 0.3rem; }
.subtitle { color: #999; font-size: 0.9rem; }

.header-actions {
  display: flex;
  gap: 0.6rem;
}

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

/* 表格 */
.table-wrap {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  overflow-x: auto;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.admin-table th {
  text-align: left;
  padding: 0.8rem 1rem;
  background: #fafafa;
  color: #666;
  font-weight: 600;
  white-space: nowrap;
  border-bottom: 1px solid #eee;
}

.admin-table td {
  padding: 0.7rem 1rem;
  border-bottom: 1px solid #f5f5f5;
  color: #444;
}

.admin-table tr:last-child td { border-bottom: none; }
.admin-table tr:hover td { background: #fafafa; }

.cell-name { font-weight: 500; color: #2c3e50; }

.tech-tag {
  display: inline-block;
  background: #e8f4fd;
  color: #3498db;
  padding: 0.1rem 0.4rem;
  border-radius: 3px;
  font-size: 0.78rem;
  margin: 0.1rem;
}

.badge {
  display: inline-block;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
  font-size: 0.78rem;
}
.badge.green { background: #d4edda; color: #155724; }
.badge.gray { background: #e8e8e8; color: #888; }
.badge.yellow { background: #fff3cd; color: #856404; }

.muted { color: #bbb; }

.cell-actions { white-space: nowrap; }

.action-btn {
  padding: 0.3rem 0.7rem;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 0.8rem;
  margin: 0 0.2rem;
  transition: opacity 0.2s;
}
.action-btn:hover { opacity: 0.8; }
.action-btn.edit { background: #e8f4fd; color: #3498db; }
.action-btn.delete { background: #fde8e8; color: #e74c3c; }

.loading, .empty { padding: 3rem; color: #999; text-align: center; }
</style>
