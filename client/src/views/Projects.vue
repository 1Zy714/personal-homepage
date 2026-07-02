<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getProjectList, getProjectStats } from '../api'
import type { Project, ProjectStats } from '../types'

// ---- 数据 ----
const projects = ref<Project[]>([])
const stats = ref<ProjectStats | null>(null)
const loading = ref(true)
const error = ref('')

// ---- 搜索与筛选 ----
const searchKeyword = ref('')
const selectedTech = ref('')
const showFeaturedOnly = ref(false)

// ---- 详情弹窗 ----
const selectedProject = ref<Project | null>(null)
const showModal = ref(false)

// ---- 所有可用技术栈（从数据中提取） ----
const allTechStacks = computed(() => {
  const techSet = new Set<string>()
  projects.value.forEach(p => {
    if (p.techStack) {
      p.techStack.split(/[,，/]/).map(t => t.trim()).filter(Boolean).forEach(t => techSet.add(t))
    }
  })
  return [...techSet].sort()
})

// ---- 筛选后的项目 ----
const filteredProjects = computed(() => {
  return projects.value.filter(p => {
    // 关键词匹配
    if (searchKeyword.value) {
      const kw = searchKeyword.value.toLowerCase()
      const matchesKeyword = (p.name?.toLowerCase().includes(kw))
        || (p.description?.toLowerCase().includes(kw))
        || (p.techStack?.toLowerCase().includes(kw))
      if (!matchesKeyword) return false
    }
    // 技术栈筛选
    if (selectedTech.value) {
      if (!p.techStack?.toLowerCase().includes(selectedTech.value.toLowerCase())) return false
    }
    // 精选筛选
    if (showFeaturedOnly.value && !p.featured) return false
    return true
  })
})

// ---- 生命周期 ----
onMounted(async () => {
  try {
    const [projRes, statsRes] = await Promise.allSettled([
      getProjectList(),
      getProjectStats(),
    ])

    if (projRes.status === 'fulfilled') {
      projects.value = projRes.value.data.data || []
    } else {
      console.error('Failed to load projects', projRes.reason)
    }

    if (statsRes.status === 'fulfilled') {
      stats.value = statsRes.value.data.data
    }
  } catch {
    error.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})

// ---- 弹窗 ----
function openDetail(project: Project) {
  selectedProject.value = project
  showModal.value = true
  document.body.style.overflow = 'hidden'
}

function closeModal() {
  showModal.value = false
  selectedProject.value = null
  document.body.style.overflow = ''
}

function formatNumber(n: number | undefined | null): string {
  if (n == null) return '0'
  return n.toLocaleString()
}

function reloadPage() {
  window.location.reload()
}
</script>

<template>
  <div class="projects">
    <h1>项目作品集</h1>
    <p class="subtitle">这里展示了我参与或独立完成的项目</p>

    <!-- 统计概览 -->
    <div v-if="stats" class="stats-row">
      <div class="stat-card">
        <span class="stat-value">{{ stats.totalProjects }}</span>
        <span class="stat-label">项目总数</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.featuredCount }}</span>
        <span class="stat-label">精选项目</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ stats.techStackStats?.length || 0 }}</span>
        <span class="stat-label">使用技术</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">{{ formatNumber(stats.totalCodeLines) }}</span>
        <span class="stat-label">代码行数</span>
      </div>
    </div>

    <!-- 搜索与筛选 -->
    <div class="filter-bar">
      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索项目名称、描述、技术栈..."
        />
      </div>

      <div class="filter-controls">
        <button
          class="filter-btn"
          :class="{ active: showFeaturedOnly }"
          @click="showFeaturedOnly = !showFeaturedOnly"
        >
          ⭐ 精选
        </button>
      </div>
    </div>

    <!-- 技术栈标签 -->
    <div v-if="allTechStacks.length > 0" class="tech-tags">
      <span
        class="tag"
        :class="{ active: selectedTech === '' }"
        @click="selectedTech = ''"
      >全部</span>
      <span
        v-for="tech in allTechStacks"
        :key="tech"
        class="tag"
        :class="{ active: selectedTech === tech }"
        @click="selectedTech = selectedTech === tech ? '' : tech"
      >{{ tech }}</span>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading">加载中...</div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <p>{{ error }}</p>
      <button @click="reloadPage">重新加载</button>
    </div>

    <!-- 空状态 -->
    <div v-else-if="filteredProjects.length === 0" class="empty">
      <p v-if="searchKeyword || selectedTech || showFeaturedOnly">没有匹配的项目，试试其他关键词</p>
      <p v-else>暂无项目数据</p>
    </div>

    <!-- 项目网格 -->
    <div v-else class="grid">
      <div
        v-for="project in filteredProjects"
        :key="project.id"
        class="card"
        @click="openDetail(project)"
      >
        <div class="card-header">
          <span class="card-title">{{ project.name }}</span>
          <span v-if="project.featured" class="featured-badge">⭐ 精选</span>
        </div>

        <p class="desc">{{ project.description }}</p>

        <div v-if="project.techStack" class="tags">
          <span
            v-for="tech in project.techStack.split(/[,，/]/).map(t => t.trim()).filter(Boolean)"
            :key="tech"
            class="tag"
          >{{ tech }}</span>
        </div>

        <div class="card-footer">
          <div v-if="project.codeLines" class="code-lines">
            📄 {{ formatNumber(project.codeLines) }} 行
          </div>
          <div class="links">
            <a v-if="project.demoUrl" :href="project.demoUrl" target="_blank" @click.stop>🔗 演示</a>
            <a v-if="project.githubUrl" :href="project.githubUrl" target="_blank" @click.stop>💻 源码</a>
          </div>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <Teleport to="body">
      <div v-if="showModal && selectedProject" class="modal-overlay" @click.self="closeModal">
        <div class="modal-content">
          <button class="modal-close" @click="closeModal">✕</button>

          <div class="modal-header">
            <h2>{{ selectedProject.name }}</h2>
            <span v-if="selectedProject.featured" class="featured-badge large">⭐ 精选项目</span>
          </div>

          <p class="modal-desc">{{ selectedProject.description }}</p>

          <div v-if="selectedProject.techStack" class="modal-section">
            <h3>🛠️ 技术栈</h3>
            <div class="tags">
              <span
                v-for="tech in selectedProject.techStack.split(/[,，/]/).map(t => t.trim()).filter(Boolean)"
                :key="tech"
                class="tag"
              >{{ tech }}</span>
            </div>
          </div>

          <div class="modal-stats">
            <div v-if="selectedProject.codeLines" class="modal-stat">
              <span class="label">代码行数</span>
              <span class="value">{{ formatNumber(selectedProject.codeLines) }}</span>
            </div>
            <div class="modal-stat">
              <span class="label">排序权重</span>
              <span class="value">{{ selectedProject.sortOrder ?? 0 }}</span>
            </div>
            <div v-if="selectedProject.createdAt" class="modal-stat">
              <span class="label">创建时间</span>
              <span class="value">{{ selectedProject.createdAt.split('T')[0] }}</span>
            </div>
          </div>

          <div class="modal-links">
            <a v-if="selectedProject.demoUrl" :href="selectedProject.demoUrl" target="_blank" class="modal-link demo">
              🔗 在线演示
            </a>
            <a v-if="selectedProject.githubUrl" :href="selectedProject.githubUrl" target="_blank" class="modal-link github">
              💻 查看源码
            </a>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.projects {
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

/* ===== 统计 ===== */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 1.2rem 0.8rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.stat-value {
  font-size: 1.6rem;
  font-weight: 700;
  color: #3498db;
}

.stat-label {
  font-size: 0.8rem;
  color: #999;
}

/* ===== 搜索与筛选 ===== */
.filter-bar {
  display: flex;
  gap: 0.8rem;
  margin-bottom: 1rem;
  align-items: center;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  padding: 0 0.8rem;
  transition: border-color 0.2s;
}

.search-box:focus-within {
  border-color: #3498db;
}

.search-icon {
  font-size: 1rem;
  margin-right: 0.4rem;
}

.search-box input {
  flex: 1;
  border: none;
  outline: none;
  padding: 0.7rem 0;
  font-size: 0.9rem;
  background: transparent;
}

.filter-controls {
  display: flex;
  gap: 0.5rem;
}

.filter-btn {
  padding: 0.6rem 1rem;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  background: #fff;
  cursor: pointer;
  font-size: 0.85rem;
  transition: all 0.2s;
  white-space: nowrap;
}

.filter-btn:hover {
  border-color: #3498db;
  color: #3498db;
}

.filter-btn.active {
  background: #3498db;
  color: #fff;
  border-color: #3498db;
}

/* ===== 技术栈标签 ===== */
.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  justify-content: center;
}

.tech-tags .tag {
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  background: #f0f0f0;
  color: #666;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.tech-tags .tag:hover {
  background: #e8f4fd;
  color: #3498db;
}

.tech-tags .tag.active {
  background: #3498db;
  color: #fff;
}

/* ===== 项目卡片 ===== */
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 1.2rem;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 1.4rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  display: flex;
  flex-direction: column;
}

.card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  gap: 0.5rem;
}

.card-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c3e50;
}

.featured-badge {
  font-size: 0.7rem;
  background: #fff3cd;
  color: #856404;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  white-space: nowrap;
  flex-shrink: 0;
}

.desc {
  color: #666;
  font-size: 0.88rem;
  line-height: 1.5;
  margin-bottom: 0.8rem;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
  margin-bottom: 0.8rem;
}

.tags .tag {
  background: #e8f4fd;
  color: #3498db;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
  font-size: 0.78rem;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.82rem;
  color: #999;
}

.code-lines {
  color: #999;
}

.links {
  display: flex;
  gap: 0.8rem;
}

.links a {
  color: #3498db;
  text-decoration: none;
}

.links a:hover {
  text-decoration: underline;
}

/* ===== 弹窗 ===== */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  max-width: 560px;
  width: 100%;
  max-height: 85vh;
  overflow-y: auto;
  padding: 1.8rem;
  position: relative;
  text-align: left;
  animation: modalIn 0.2s ease;
}

@keyframes modalIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.modal-close {
  position: absolute;
  top: 0.8rem;
  right: 0.8rem;
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #999;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.modal-close:hover {
  background: #f0f0f0;
}

.modal-header {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.modal-header h2 {
  color: #2c3e50;
  font-size: 1.4rem;
}

.featured-badge.large {
  font-size: 0.78rem;
  padding: 0.25rem 0.6rem;
}

.modal-desc {
  color: #555;
  line-height: 1.7;
  margin-bottom: 1.2rem;
  font-size: 0.95rem;
}

.modal-section {
  margin-bottom: 1.2rem;
}

.modal-section h3 {
  color: #2c3e50;
  font-size: 0.95rem;
  margin-bottom: 0.5rem;
}

.modal-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.8rem;
  margin-bottom: 1.2rem;
}

.modal-stat {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 0.6rem;
  text-align: center;
}

.modal-stat .label {
  display: block;
  font-size: 0.75rem;
  color: #999;
  margin-bottom: 0.2rem;
}

.modal-stat .value {
  font-size: 1rem;
  font-weight: 600;
  color: #2c3e50;
}

.modal-links {
  display: flex;
  gap: 0.8rem;
}

.modal-link {
  flex: 1;
  text-align: center;
  padding: 0.7rem;
  border-radius: 10px;
  text-decoration: none;
  font-size: 0.9rem;
  transition: opacity 0.2s;
}

.modal-link:hover {
  opacity: 0.85;
}

.modal-link.demo {
  background: #3498db;
  color: #fff;
}

.modal-link.github {
  background: #2c3e50;
  color: #fff;
}

/* ===== 通用状态 ===== */
.loading,
.error-state,
.empty {
  padding: 3rem;
  color: #999;
}

.error-state button {
  margin-top: 0.8rem;
  padding: 0.5rem 1.2rem;
  background: #3498db;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}

/* ===== 响应式 ===== */
@media (max-width: 700px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-bar {
    flex-direction: column;
  }

  .search-box {
    width: 100%;
  }

  .grid {
    grid-template-columns: 1fr;
  }

  .modal-stats {
    grid-template-columns: 1fr;
  }
}
</style>
