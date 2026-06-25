<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const navItems = [
  { path: '/', name: '首页' },
  { path: '/projects', name: '项目' },
  { path: '/blog', name: '博客' },
  { path: '/skills', name: '技能' },
  { path: '/contact', name: '联系' },
]
</script>

<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <div class="logo" @click="router.push('/')">Homepage</div>
      <div class="nav-links">
        <div
          v-for="item in navItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
          @click="router.push(item.path)"
        >
          {{ item.name }}
        </div>
      </div>
    </div>
  </nav>
</template>

<style scoped>
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 1rem;
  height: 60px;
}

.logo {
  font-size: 1.3rem;
  font-weight: 700;
  color: #2c3e50;
  cursor: pointer;
}

.nav-links {
  display: flex;
  gap: 0.2rem;
}

.nav-item {
  padding: 0.5rem 1rem;
  cursor: pointer;
  border-radius: 6px;
  color: #555;
  transition: all 0.2s;
}

.nav-item:hover {
  background: #f0f0f0;
  color: #2c3e50;
}

.nav-item.active {
  background: #3498db;
  color: #fff;
}
</style>