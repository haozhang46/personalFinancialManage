<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 style="text-align:center;margin-bottom:24px;color:#e0e0e0">个人财务管理</h2>
      <el-form @submit.prevent="handleLogin">
        <el-form-item><el-input v-model="email" placeholder="邮箱" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" show-password /></el-form-item>
        <el-form-item><el-button type="primary" native-type="submit" :loading="loading" style="width:100%">登录</el-button></el-form-item>
      </el-form>
      <p style="text-align:center;font-size:14px;color:#909399">还没有账号？<el-link type="primary" @click="showRegister = true">注册</el-link></p>
    </el-card>

    <el-dialog v-model="showRegister" title="注册" width="400px">
      <el-form @submit.prevent="handleRegister">
        <el-form-item><el-input v-model="displayName" placeholder="昵称" /></el-form-item>
        <el-form-item><el-input v-model="regEmail" placeholder="邮箱" /></el-form-item>
        <el-form-item><el-input v-model="regPassword" type="password" placeholder="密码" show-password /></el-form-item>
        <el-button type="primary" native-type="submit" :loading="regLoading" style="width:100%">注册</el-button>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()

const email = ref(''), password = ref(''), loading = ref(false)
const showRegister = ref(false), displayName = ref(''), regEmail = ref(''), regPassword = ref(''), regLoading = ref(false)

async function handleLogin() {
  loading.value = true
  try { await auth.login(email.value, password.value); router.push('/dashboard') }
  catch (e: any) { ElMessage.error(e.message || '登录失败') }
  finally { loading.value = false }
}

async function handleRegister() {
  regLoading.value = true
  try { await auth.register(regEmail.value, regPassword.value, displayName.value); showRegister.value = false; router.push('/dashboard') }
  catch (e: any) { ElMessage.error(e.message || '注册失败') }
  finally { regLoading.value = false }
}
</script>

<style scoped>
.login-page { display: flex; align-items: center; justify-content: center; min-height: 100vh; background: #141414; }
.login-card { width: 400px; }
</style>
