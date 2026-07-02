<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBlogList, deleteBlog } from '../../api'
import type { BlogItem } from '../../types'

const router = useRouter()
const blogs = ref<BlogItem[]>([])
const loading = ref(true)

async function fetchData() {
  loading.value = true
  try {
    const res = await getBlogList({ page: 1, size: 100 })
    blogs.value = res.data.data?.records || []
  } catch {
    console.error('加载博客失败')
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

async function handleDelete(id: number, title: string) {
  if (!confirm(`确定删除文章「${title}」？此操作不可恢复。`)) return
  try {
    await deleteBlog(id)
    fetchData()
  } catch {
    alert('删除失败')
  }
}

function editBlog(id: number) {
  router.push(`/admin/blogs/${id}/edit`)
}
</script>

<template>
  <div class="admin-page">
    <div class="page-header">
      <div>
        <h1>博客管理</h1>
        <p class="subtitle">共 {{ blogs.length }} 篇文章</p>
      </div>
      <div class="header-actions">
        <button class="btn-secondary" @click="router.push('/admin')">← 返回</button>
        <button class="btn-primary" @click="router.push('/admin/blogs/new')">+ 新建文章</button>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="blogs.length === 0" class="empty"><p>暂无文章</p></div>

    <div v-else class="table-wrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>分类</th>
            <th>标签</th>
            <th>浏览量</th>
            <th>发布时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="b in blogs" :key="b.id">
            <td>{{ b.id }}</td>
            <td class="cell-title">{{ b.title }}</td>
            <td><span class="badge blue">{{ b.category || '-' }}</span></td>
            <td>
              <span class="tag" v-for="t in (b.tags || '').split(',').filter(Boolean)" :key="t">{{ t.trim() }}</span>
              <span v-if="!b.tags" class="muted">-</span>
            </td>
            <td>{{ b.viewCount ?? 0 }}</td>
            <td class="cell-date">{{ b.createdAt?.split('T')[0] || '-' }}</td>
            <td class="cell-actions">
              <button class="action-btn edit" @click="editBlog(b.id)">编辑</button>
              <button class="action-btn delete" @click="handleDelete(b.id, b.title)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.admin-page { max-width: 1100px; margin: 0 auto; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

h1 { color: #2c3e50; margin-bottom: 0.3rem; }
.subtitle { color: #999; font-size: 0.9rem; }
.header-actions { display: flex; gap: 0.6rem; }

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

.cell-title { font-weight: 500; color: #2c3e50; max-width: 250px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.cell-date { white-space: nowrap; }

.badge.blue { background: #e8f4fd; color: #3498db; padding: 0.15rem 0.5rem; border-radius: 4px; font-size: 0.78rem; }

.tag {
  display: inline-block;
  background: #e8f4fd;
  color: #3498db;
  padding: 0.1rem 0.4rem;
  border-radius: 3px;
  font-size: 0.78rem;
  margin: 0.1rem;
}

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
