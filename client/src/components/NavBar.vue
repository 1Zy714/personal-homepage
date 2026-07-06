<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const navItems = [
  { path: '/', name: '首页' },
  { path: '/projects', name: '项目' },
  { path: '/blog', name: '博客' },
  { path: '/skills', name: '技能' },
  { path: '/ai', name: 'AI 助手' },
  { path: '/tools', name: '工具' },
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
        <div class="nav-divider"></div>
        <div
          v-if="!authStore.isLoggedIn"
          class="nav-item"
          :class="{ active: route.path === '/auth' }"
          @click="router.push('/auth')"
        >
          登录
        </div>
        <template v-else>
          <div
            class="nav-item"
            :class="{ active: route.path.startsWith('/admin') }"
            @click="router.push('/admin')"
          >
            管理
          </div>
          <div class="nav-item logout" @click="authStore.logout(); router.push('/')">
            退出
          </div>
        </template>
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

.nav-item.logout {
  color: #e74c3c;
}

.nav-item.logout:hover {
  background: #fde8e8;
}

.nav-divider {
  width: 1px;
  height: 24px;
  background: #e0e0e0;
  margin: 0 0.3rem;
  align-self: center;
}
</style>