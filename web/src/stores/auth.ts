import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, setTokenGetter, type UserResponse } from '@pfm/api-client'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserResponse | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))

  setTokenGetter(() => token.value)

  const isLoggedIn = computed(() => !!token.value)

  async function login(email: string, password: string) {
    const res = await authApi.login({ email, password })
    token.value = res.token; user.value = res.user
    localStorage.setItem('token', res.token)
  }

  async function register(email: string, password: string, displayName: string) {
    const res = await authApi.register({ email, password, displayName })
    token.value = res.token; user.value = res.user
    localStorage.setItem('token', res.token)
  }

  function logout() {
    token.value = null; user.value = null
    localStorage.removeItem('token')
  }

  return { user, token, isLoggedIn, login, register, logout }
})
