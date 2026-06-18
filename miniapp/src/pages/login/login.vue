<template>
  <view class="page">
    <text class="title">个人财务管理</text>
    <input v-model="email" placeholder="邮箱" class="input" placeholder-style="color:#555" />
    <input v-model="password" placeholder="密码" type="password" class="input" placeholder-style="color:#555" />
    <button @tap="handleLogin" :loading="loading" class="login-btn">登录</button>
    <text class="link" @tap="showRegister = !showRegister">没有账号？注册</text>

    <view v-if="showRegister" class="register-form">
      <input v-model="displayName" placeholder="昵称" class="input" placeholder-style="color:#555" />
      <input v-model="regEmail" placeholder="邮箱" class="input" placeholder-style="color:#555" />
      <input v-model="regPassword" placeholder="密码" type="password" class="input" placeholder-style="color:#555" />
      <button @tap="handleRegister" :loading="regLoading" class="login-btn">注册</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const email = ref(''), password = ref(''), loading = ref(false)
const showRegister = ref(false), displayName = ref(''), regEmail = ref(''), regPassword = ref(''), regLoading = ref(false)

async function handleLogin() {
  loading.value = true
  try { await auth.login(email.value, password.value); uni.switchTab({ url: '/pages/index/index' }) }
  catch (e: any) { uni.showToast({ title: e.message || '登录失败', icon: 'error' }) }
  finally { loading.value = false }
}

async function handleRegister() {
  regLoading.value = true
  try { await auth.register(regEmail.value, regPassword.value, displayName.value); showRegister.value = false; uni.switchTab({ url: '/pages/index/index' }) }
  catch (e: any) { uni.showToast({ title: e.message || '注册失败', icon: 'error' }) }
  finally { regLoading.value = false }
}
</script>

<style scoped>
.page { padding: 48px 24px; background: #0f0f23; min-height: 100vh; display: flex; flex-direction: column; align-items: center; }
.title { font-size: 24px; color: #fff; margin-bottom: 48px; font-weight: 700; }
.input { width: 100%; padding: 12px; background: #16213e; border-radius: 8px; color: #fff; margin-bottom: 16px; box-sizing: border-box; }
.login-btn { width: 100%; padding: 14px; background: #409eff; color: #fff; border-radius: 8px; font-size: 16px; border: none; }
.link { color: #409eff; font-size: 14px; margin-top: 16px; }
.register-form { margin-top: 24px; width: 100%; }
</style>
