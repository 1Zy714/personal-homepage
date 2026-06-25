import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getProfile } from '../api'
import type { UserProfile } from '../types'

export const useAppStore = defineStore('app', () => {
  const profile = ref<UserProfile | null>(null)
  const loading = ref(false)

  async function fetchProfile() {
    loading.value = true
    try {
      const res = await getProfile()
      profile.value = res.data.data
    } catch {
      console.warn('Failed to fetch profile')
    } finally {
      loading.value = false
    }
  }

  return { profile, loading, fetchProfile }
})
