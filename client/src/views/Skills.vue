<script setup lang="ts">
import { ref } from 'vue'

const skillCategories = ref([
  {
    name: '前端',
    skills: [
      { name: 'Vue 3', level: 85 },
      { name: 'TypeScript', level: 80 },
      { name: 'React', level: 70 },
      { name: 'HTML/CSS', level: 90 },
    ],
  },
  {
    name: '后端',
    skills: [
      { name: 'Spring Boot', level: 80 },
      { name: 'Node.js', level: 75 },
      { name: 'Java', level: 85 },
      { name: 'Python', level: 70 },
    ],
  },
  {
    name: '数据库 & 中间件',
    skills: [
      { name: 'MySQL', level: 80 },
      { name: 'Redis', level: 70 },
      { name: 'RabbitMQ', level: 65 },
      { name: 'Docker', level: 70 },
    ],
  },
])
</script>

<template>
  <div class="skills">
    <h1>技能展示</h1>
    <p class="subtitle">我熟悉的技术与工具</p>

    <div v-for="cat in skillCategories" :key="cat.name" class="category">
      <h2>{{ cat.name }}</h2>
      <div v-for="skill in cat.skills" :key="skill.name" class="skill-item">
        <div class="skill-info">
          <span>{{ skill.name }}</span>
          <span>{{ skill.level }}%</span>
        </div>
        <div class="progress-bar">
          <div class="progress" :style="{ width: skill.level + '%' }"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.skills {
  max-width: 700px;
  margin: 0 auto;
  text-align: center;
}

h1 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #777;
  margin-bottom: 2.5rem;
}

.category {
  margin-bottom: 2rem;
  text-align: left;
}

.category h2 {
  color: #3498db;
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.skill-item {
  margin-bottom: 1rem;
}

.skill-info {
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
  color: #555;
  margin-bottom: 0.3rem;
}

.progress-bar {
  height: 10px;
  background: #e8e8e8;
  border-radius: 5px;
  overflow: hidden;
}

.progress {
  height: 100%;
  background: linear-gradient(90deg, #3498db, #2ecc71);
  border-radius: 5px;
  transition: width 0.6s ease;
}
</style>