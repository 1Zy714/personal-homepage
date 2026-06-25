<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面未找到</p>
    <button class="back-btn" @click="router.push('/')">返回首页</button>
  </div>
</template>

<style scoped>
.not-found {
  text-align: center;
  padding: 4rem 1rem;
}

h1 {
  font-size: 5rem;
  color: #3498db;
  margin-bottom: 1rem;
}

p {
  font-size: 1.2rem;
  color: #777;
  margin-bottom: 2rem;
}

.back-btn {
  background: #3498db;
  color: #fff;
  border: none;
  padding: 0.7rem 1.5rem;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}

.back-btn:hover {
  background: #2980b9;
}
</style>