<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getProjectList } from '../api'
import type { Project } from '../types'

const projects = ref<Project[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getProjectList()
    projects.value = res.data.data || []
  } catch {
    console.error('Failed to load projects')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="projects">
    <h1>项目作品集</h1>
    <p class="subtitle">这里展示了我参与或独立完成的项目</p>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="projects.length === 0" class="empty">
      <p>暂无项目数据</p>
    </div>

    <div v-else class="grid">
      <div v-for="project in projects" :key="project.id" class="card">
        <div class="card-header">{{ project.name }}</div>
        <p class="desc">{{ project.description }}</p>
        <div v-if="project.techStack" class="tags">
          <span v-for="tech in project.techStack.split(',')" :key="tech" class="tag">
            {{ tech.trim() }}
          </span>
        </div>
        <div class="links">
          <a v-if="project.demoUrl" :href="project.demoUrl" target="_blank">🔗 演示</a>
          <a v-if="project.githubUrl" :href="project.githubUrl" target="_blank">💻 源码</a>
        </div>
      </div>
    </div>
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

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 1.5rem;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  text-align: left;
}

.card-header {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.desc {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.5;
  margin-bottom: 1rem;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
  margin-bottom: 1rem;
}

.tag {
  background: #e8f4fd;
  color: #3498db;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
  font-size: 0.8rem;
}

.links {
  display: flex;
  gap: 1rem;
}

.links a {
  color: #3498db;
  text-decoration: none;
  font-size: 0.9rem;
}

.loading,
.empty {
  padding: 3rem;
  color: #999;
}
</style>