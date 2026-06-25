<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBlogList } from '../api'
import type { BlogItem } from '../types'

const router = useRouter()
const blogs = ref<BlogItem[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getBlogList({ page: 1, size: 20 })
    blogs.value = res.data.data?.records || []
  } catch {
    console.error('Failed to load blogs')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="blog">
    <h1>博客文章</h1>
    <p class="subtitle">技术分享与学习笔记</p>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="blogs.length === 0" class="empty">
      <p>暂无文章</p>
    </div>

    <div v-else class="list">
      <div
        v-for="blog in blogs"
        :key="blog.id"
        class="post-card"
        @click="router.push(`/blog/${blog.id}`)"
      >
        <h3>{{ blog.title }}</h3>
        <p>{{ blog.summary }}</p>
        <div class="meta">
          <span v-if="blog.category" class="category">{{ blog.category }}</span>
          <span class="date">{{ blog.createdAt?.split('T')[0] }}</span>
          <span class="views">👁️ {{ blog.viewCount || 0 }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.blog {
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

.list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  text-align: left;
}

.post-card {
  background: #fff;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s;
}

.post-card:hover {
  transform: translateY(-2px);
}

.post-card h3 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.post-card p {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.5;
}

.meta {
  display: flex;
  gap: 1rem;
  margin-top: 0.8rem;
  font-size: 0.8rem;
  color: #999;
}

.category {
  background: #e8f4fd;
  color: #3498db;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
}

.loading,
.empty {
  padding: 3rem;
  color: #999;
}
</style>