<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getBlogDetail } from '../api'
import type { BlogDetail } from '../types'

const route = useRoute()
const router = useRouter()
const blog = ref<BlogDetail | null>(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const res = await getBlogDetail(id)
    blog.value = res.data.data
  } catch {
    console.error('Failed to load blog detail')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="blog-post">
    <button class="back" @click="router.push('/blog')">← 返回列表</button>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="!blog" class="empty">文章不存在</div>

    <template v-else>
      <h1>{{ blog.title }}</h1>
      <div class="meta">
        <span v-if="blog.category" class="category">{{ blog.category }}</span>
        <span>{{ blog.createdAt?.split('T')[0] }}</span>
        <span>👁️ {{ blog.viewCount }}</span>
      </div>
      <div class="content">{{ blog.content }}</div>
    </template>
  </div>
</template>

<style scoped>
.blog-post {
  max-width: 800px;
  margin: 0 auto;
}

.back {
  background: none;
  border: 1px solid #ddd;
  padding: 0.4rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  color: #666;
  margin-bottom: 1.5rem;
}

.back:hover {
  background: #f5f5f5;
}

h1 {
  color: #2c3e50;
  margin-bottom: 0.8rem;
}

.meta {
  display: flex;
  gap: 1rem;
  font-size: 0.85rem;
  color: #999;
  margin-bottom: 2rem;
}

.category {
  background: #e8f4fd;
  color: #3498db;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
}

.content {
  line-height: 1.8;
  color: #444;
  white-space: pre-wrap;
}

.loading,
.empty {
  padding: 3rem;
  text-align: center;
  color: #999;
}
</style>