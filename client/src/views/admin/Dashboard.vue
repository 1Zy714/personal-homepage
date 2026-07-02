<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { getProjectStats } from '../../api'
import type { ProjectStats } from '../../types'

const router = useRouter()
const authStore = useAuthStore()
const stats = ref<ProjectStats | null>(null)

onMounted(async () => {
  try {
    const res = await getProjectStats()
    stats.value = res.data.data
  } catch { /* ignore */ }
})

function logout() {
  authStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="admin-dashboard">
    <div class="admin-header">
      <div>
        <h1>管理后台</h1>
        <p class="subtitle">管理博客、项目等内容</p>
      </div>
      <button class="logout-btn" @click="logout">退出登录</button>
    </div>

    <!-- 快捷卡片 -->
    <div class="quick-grid">
      <router-link to="/admin/projects" class="admin-card">
        <span class="card-icon">📂</span>
        <span class="card-title">项目管理</span>
        <span class="card-desc">添加、编辑、删除项目</span>
      </router-link>
      <router-link to="/admin/blogs" class="admin-card">
        <span class="card-icon">📝</span>
        <span class="card-title">博客管理</span>
        <span class="card-desc">管理博客文章</span>
      </router-link>
      <router-link to="/admin/contacts" class="admin-card">
        <span class="card-icon">✉️</span>
        <span class="card-title">留言管理</span>
        <span class="card-desc">查看访客留言</span>
      </router-link>
    </div>

    <!-- 统计概览 -->
    <div v-if="stats" class="stats-section">
      <h2>项目概览</h2>
      <div class="stats-grid">
        <div class="stat-item">
          <span class="stat-value">{{ stats.totalProjects }}</span>
          <span class="stat-label">项目总数</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.visibleCount }}</span>
          <span class="stat-label">可见</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.hiddenCount }}</span>
          <span class="stat-label">隐藏</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.featuredCount }}</span>
          <span class="stat-label">精选</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ (stats.totalCodeLines ?? 0).toLocaleString() }}</span>
          <span class="stat-label">代码行数</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-dashboard {
  max-width: 900px;
  margin: 0 auto;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
}

h1 {
  color: #2c3e50;
  margin-bottom: 0.3rem;
}

.subtitle {
  color: #999;
  font-size: 0.9rem;
}

.logout-btn {
  background: none;
  border: 1px solid #e0e0e0;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  color: #e74c3c;
  cursor: pointer;
  font-size: 0.85rem;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: #e74c3c;
  color: #fff;
  border-color: #e74c3c;
}

/* 快捷卡片 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 2.5rem;
}

.admin-card {
  background: #fff;
  border-radius: 14px;
  padding: 1.5rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.06);
  text-decoration: none;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  transition: transform 0.2s, box-shadow 0.2s;
}

.admin-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.card-icon {
  font-size: 2rem;
  margin-bottom: 0.3rem;
}

.card-title {
  font-size: 1.05rem;
  font-weight: 600;
  color: #2c3e50;
}

.card-desc {
  font-size: 0.82rem;
  color: #999;
}

/* 统计 */
.stats-section h2 {
  color: #2c3e50;
  font-size: 1.1rem;
  margin-bottom: 1rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 0.8rem;
}

.stat-item {
  background: #fff;
  border-radius: 10px;
  padding: 1rem;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-value {
  display: block;
  font-size: 1.4rem;
  font-weight: 700;
  color: #3498db;
  margin-bottom: 0.2rem;
}

.stat-label {
  font-size: 0.78rem;
  color: #999;
}

@media (max-width: 700px) {
  .quick-grid {
    grid-template-columns: 1fr;
  }
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
