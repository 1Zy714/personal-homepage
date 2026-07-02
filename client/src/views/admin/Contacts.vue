<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getContactList } from '../../api'
import type { ContactItem } from '../../types'

const router = useRouter()
const contacts = ref<ContactItem[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getContactList(1, 50)
    contacts.value = res.data.data?.records || []
  } catch {
    console.error('加载留言失败')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="admin-page">
    <div class="page-header">
      <div>
        <h1>留言管理</h1>
        <p class="subtitle">共 {{ contacts.length }} 条留言</p>
      </div>
      <button class="btn-secondary" @click="router.push('/admin')">← 返回</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="contacts.length === 0" class="empty"><p>暂无留言</p></div>

    <div v-else class="table-wrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>姓名</th>
            <th>邮箱</th>
            <th>留言内容</th>
            <th>状态</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in contacts" :key="c.id">
            <td>{{ c.id }}</td>
            <td class="cell-name">{{ c.name }}</td>
            <td><a :href="`mailto:${c.email}`" class="email-link">{{ c.email }}</a></td>
            <td class="cell-message">{{ c.message }}</td>
            <td>
              <span class="badge" :class="c.isRead ? 'gray' : 'green'">
                {{ c.isRead ? '已读' : '未读' }}
              </span>
            </td>
            <td class="cell-date">{{ c.createdAt?.split('T')[0] || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

h1 { color: #2c3e50; margin-bottom: 0.3rem; }
.subtitle { color: #999; font-size: 0.9rem; }

.btn-secondary {
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  background: #f0f0f0;
  color: #555;
  transition: opacity 0.2s;
}
.btn-secondary:hover { opacity: 0.85; }

.table-wrap {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  overflow-x: auto;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.admin-table th {
  text-align: left;
  padding: 0.8rem 1rem;
  background: #fafafa;
  color: #666;
  font-weight: 600;
  white-space: nowrap;
  border-bottom: 1px solid #eee;
}

.admin-table td {
  padding: 0.7rem 1rem;
  border-bottom: 1px solid #f5f5f5;
  color: #444;
}

.admin-table tr:last-child td { border-bottom: none; }
.admin-table tr:hover td { background: #fafafa; }

.cell-name { font-weight: 500; color: #2c3e50; }
.cell-message { max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: #666; }
.cell-date { white-space: nowrap; }

.email-link { color: #3498db; text-decoration: none; }
.email-link:hover { text-decoration: underline; }

.badge {
  display: inline-block;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
  font-size: 0.78rem;
}
.badge.green { background: #d4edda; color: #155724; }
.badge.gray { background: #e8e8e8; color: #888; }

.loading, .empty { padding: 3rem; color: #999; text-align: center; }
</style>
