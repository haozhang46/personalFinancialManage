<template>
  <div class="app-layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">💰 个人财务</div>
        <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
          <el-menu-item index="/dashboard"><el-icon><DataAnalysis /></el-icon><span>数据仪表盘</span></el-menu-item>
          <el-menu-item index="/ledger"><el-icon><List /></el-icon><span>账单管理</span></el-menu-item>
          <el-menu-item index="/import"><el-icon><Upload /></el-icon><span>CSV 导入</span></el-menu-item>
          <el-menu-item index="/categories"><el-icon><FolderOpened /></el-icon><span>分类管理</span></el-menu-item>
          <el-menu-item index="/budgets"><el-icon><TrendCharts /></el-icon><span>预算管理</span></el-menu-item>
          <el-menu-item index="/debts"><el-icon><CreditCard /></el-icon><span>债务管理</span></el-menu-item>
          <el-menu-item index="/agent"><el-icon><ChatDotSquare /></el-icon><span>Agent 建议</span></el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header>
          <span style="color:#a0a0b0">{{ auth.user?.email }}</span>
          <el-button text @click="handleLogout">退出</el-button>
        </el-header>
        <el-main><router-view /></el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

function handleLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-layout { height: 100vh; }
.el-container { height: 100%; }
.el-aside { background-color: #304156; overflow: hidden; }
.logo { color: #fff; font-size: 18px; font-weight: 700; padding: 16px; text-align: center; border-bottom: 1px solid #4a5a6a; }
.el-header { display: flex; align-items: center; justify-content: flex-end; gap: 16px; background: #1d1e1f; border-bottom: 1px solid #333; }
.el-main { background: #141414; padding: 20px; }
</style>
