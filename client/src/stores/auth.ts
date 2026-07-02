import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getToken, setToken, removeToken } from '../api'
import type { LoginForm } from '../types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getToken())
  const loading = ref(false)
  const error = ref('')

  const isLoggedIn = computed(() => !!token.value)

  async function login(form: LoginForm) {
    loading.value = true
    error.value = ''
    try {
      const res = await loginApi(form)
      const data = res.data
      if (data.code === 200) {
        const newToken = data.data.token
        token.value = newToken
        setToken(newToken)
        return true
      } else {
        error.value = data.message || '登录失败'
        return false
      }
    } catch (e: any) {
      error.value = e.response?.data?.message || '登录失败，请检查用户名密码'
      return false
    } finally {
      loading.value = false
    }
  }

  function logout() {
    token.value = null
    removeToken()
  }

  return { token, loading, error, isLoggedIn, login, logout }
})
