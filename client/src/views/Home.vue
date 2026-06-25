<script setup lang="ts">
import { useAppStore } from '../stores/app'

const appStore = useAppStore()
</script>

<template>
  <div class="home">
    <div class="hero">
      <div class="avatar">{{ appStore.profile?.nickname?.[0] || '?' }}</div>
      <h1>{{ appStore.profile?.nickname || '欢迎来访' }}</h1>
      <p class="bio">{{ appStore.profile?.bio || '个人主页，展示项目与博客' }}</p>
    </div>

    <div class="section">
      <h2>关于我</h2>
      <p>热爱技术与创新，致力于构建优秀的 Web 应用。</p>
    </div>

    <div class="quick-links">
      <router-link to="/projects" class="card">
        <h3>📂 项目</h3>
        <p>查看我的作品集</p>
      </router-link>
      <router-link to="/blog" class="card">
        <h3>📝 博客</h3>
        <p>阅读技术文章</p>
      </router-link>
      <router-link to="/contact" class="card">
        <h3>📧 联系</h3>
        <p>与我取得联系</p>
      </router-link>
    </div>
  </div>
</template>

<style scoped>
.home {
  text-align: center;
}

.hero {
  padding: 3rem 0;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3498db, #2ecc71);
  color: #fff;
  font-size: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1.5rem;
}

h1 {
  font-size: 2.2rem;
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.bio {
  color: #777;
  font-size: 1.1rem;
}

.section {
  max-width: 600px;
  margin: 2rem auto;
  padding: 1.5rem;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section h2 {
  margin-bottom: 1rem;
  color: #2c3e50;
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-top: 2rem;
}

.card {
  display: block;
  padding: 1.5rem;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  text-decoration: none;
  color: inherit;
  transition: transform 0.2s;
}

.card:hover {
  transform: translateY(-4px);
}

.card h3 {
  margin-bottom: 0.5rem;
  color: #3498db;
}

.card p {
  color: #777;
  font-size: 0.9rem;
}

@media (max-width: 600px) {
  .quick-links {
    grid-template-columns: 1fr;
  }
}
</style>