<template>
  <view class="page">
    <view class="profile-card" v-if="auth.isLoggedIn">
      <view class="avatar">{{ auth.user?.displayName?.[0] || '?' }}</view>
      <text class="name">{{ auth.user?.displayName }}</text>
      <text class="email">{{ auth.user?.email }}</text>
    </view>
    <view class="profile-card" v-else>
      <view class="avatar">?</view>
      <text class="name">未登录</text>
      <button class="login-btn" @tap="uni.navigateTo({ url: '/pages/login/login' })">登录</button>
    </view>

    <view class="menu-list">
      <view class="menu-item" @tap="uni.navigateTo({ url: '/pages/bill-list/bill-list' })"><text>账单列表</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="uni.navigateTo({ url: '/pages/category-edit/category-edit' })"><text>分类管理</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="uni.navigateTo({ url: '/pages/budget-edit/budget-edit' })"><text>预算管理</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="uni.navigateTo({ url: '/pages/debt-edit/debt-edit' })"><text>债务管理</text><text class="arrow">></text></view>
      <view v-if="auth.isLoggedIn" class="menu-item" @tap="handleLogout"><text>退出登录</text><text class="arrow">></text></view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'
const auth = useAuthStore()

function handleLogout() {
  uni.showModal({ title: '确定退出？', success: (res: any) => { if (res.confirm) { auth.logout() } } })
}
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.profile-card { display: flex; flex-direction: column; align-items: center; padding: 24px; background: #16213e; border-radius: 12px; margin-bottom: 16px; }
.avatar { width: 56px; height: 56px; border-radius: 50%; background: #409eff; color: #fff; text-align: center; line-height: 56px; font-size: 24px; margin-bottom: 8px; }
.name { font-size: 18px; color: #fff; }
.email { font-size: 12px; color: #a0a0b0; margin-top: 4px; }
.login-btn { margin-top: 12px; background: #409eff; color: #fff; font-size: 14px; }
.menu-list { background: #16213e; border-radius: 12px; overflow: hidden; }
.menu-item { display: flex; justify-content: space-between; padding: 14px 16px; border-bottom: 1px solid #2a2a4e; color: #d0d0e0; font-size: 14px; }
.arrow { color: #555; }
</style>
