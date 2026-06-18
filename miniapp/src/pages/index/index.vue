<template>
  <view class="page">
    <view class="summary-cards">
      <view class="card"><text class="label">本月收入</text><text class="value income">¥{{ income }}</text></view>
      <view class="card"><text class="label">本月支出</text><text class="value expense">¥{{ expense }}</text></view>
      <view class="card"><text class="label">结余</text><text class="value" :class="net >= 0 ? 'income' : 'expense'">¥{{ Math.abs(net).toFixed(2) }}</text></view>
    </view>

    <view class="list-card">
      <text class="card-title">今日账单</text>
      <view v-for="entry in todayEntries" :key="entry.id" class="entry-row">
        <text>{{ entry.category }}</text>
        <text :class="entry.entryType === 'EXPENSE' ? 'expense' : 'income'">{{ entry.entryType === 'EXPENSE' ? '-' : '+' }}¥{{ entry.amount }}</text>
      </view>
      <view v-if="todayEntries.length === 0" class="empty">暂无记录</view>
    </view>

    <view class="quick-actions">
      <button class="action-btn" @tap="uni.switchTab({ url: '/pages/record/record' })">记一笔</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onShow } from 'vue'
import { useLedgerStore } from '@/stores/ledger'
import { useStatsStore } from '@/stores/stats'

const ledger = useLedgerStore()
const stats = useStatsStore()

const income = computed(() => stats.monthly?.incomeTotal || '0')
const expense = computed(() => stats.monthly?.expenseTotal || '0')
const net = computed(() => parseFloat(income.value) - parseFloat(expense.value))
const todayStr = new Date().toISOString().substring(0, 10)
const todayEntries = ref<any[]>([])

onShow(async () => {
  const now = new Date()
  await Promise.all([
    stats.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`),
    ledger.fetchEntries()
  ])
  todayEntries.value = ledger.entries.filter((e: any) => e.entryDate === todayStr)
})
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.summary-cards { display: flex; gap: 12px; margin-bottom: 16px; }
.card { flex: 1; background: #16213e; border-radius: 12px; padding: 16px; text-align: center; }
.label { font-size: 12px; color: #a0a0b0; display: block; }
.value { font-size: 20px; font-weight: 700; margin-top: 4px; display: block; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
.list-card { background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 16px; }
.card-title { font-size: 14px; color: #a0a0b0; margin-bottom: 12px; display: block; }
.entry-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #2a2a4e; }
.empty { text-align: center; color: #909399; padding: 24px; }
.quick-actions { margin-top: 16px; }
.action-btn { width: 100%; padding: 14px; background: #409eff; color: #fff; border: none; border-radius: 8px; font-size: 16px; }
</style>
