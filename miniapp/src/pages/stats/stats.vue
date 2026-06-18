<template>
  <view class="page">
    <view class="period-toggle">
      <view :class="['period-item', period === '月' && 'period-active']" @tap="period = '月'">月</view>
      <view :class="['period-item', period === '年' && 'period-active']" @tap="period = '年'">年</view>
    </view>

    <view class="summary-row">
      <text>支出：<text class="expense">¥{{ stats.monthly?.expenseTotal || '0' }}</text></text>
      <text>收入：<text class="income">¥{{ stats.monthly?.incomeTotal || '0' }}</text></text>
    </view>

    <view class="ranking-list">
      <view v-for="(item, i) in (stats.monthly?.topCategories || [])" :key="i" class="rank-item">
        <text class="rank-index">{{ i + 1 }}</text>
        <text>{{ item.category }}</text>
        <text class="rank-amount">¥{{ item.amount }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useStatsStore } from '@/stores/stats'

const stats = useStatsStore()
const period = ref('月')

onMounted(() => {
  const now = new Date()
  stats.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
})
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.period-toggle { display: flex; justify-content: center; gap: 24px; margin-bottom: 16px; }
.period-item { color: #a0a0b0; padding: 4px 16px; }
.period-active { color: #409eff; font-weight: 700; border-bottom: 2px solid #409eff; }
.summary-row { display: flex; justify-content: space-around; background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 16px; font-size: 14px; }
.income { color: #67c23a; font-weight: 700; }
.expense { color: #f56c6c; font-weight: 700; }
.ranking-list { background: #16213e; border-radius: 12px; padding: 16px; }
.rank-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #2a2a4e; }
.rank-index { width: 24px; height: 24px; border-radius: 50%; background: #409eff; color: #fff; text-align: center; line-height: 24px; font-size: 12px; }
.rank-amount { margin-left: auto; }
</style>
