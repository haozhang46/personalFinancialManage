<template>
  <view class="page">
    <view class="filter-row">
      <picker mode="date" :value="startDate" @change="(e: any) => { startDate = e.detail.value; loadData() }"><text class="filter-btn">{{ startDate || '开始日期' }}</text></picker>
      <picker mode="date" :value="endDate" @change="(e: any) => { endDate = e.detail.value; loadData() }"><text class="filter-btn">{{ endDate || '结束日期' }}</text></picker>
    </view>

    <view v-for="entry in ledger.entries" :key="entry.id" class="bill-item">
      <view>
        <text class="bill-category">{{ entry.category }}</text>
        <text class="bill-date">{{ entry.entryDate }}</text>
      </view>
      <text :class="entry.entryType === 'EXPENSE' ? 'bill-expense' : 'bill-income'">{{ entry.entryType === 'EXPENSE' ? '-' : '+' }}¥{{ entry.amount }}</text>
    </view>
    <view v-if="ledger.entries.length === 0" class="empty">暂无账单</view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useLedgerStore } from '@/stores/ledger'

const ledger = useLedgerStore()
const startDate = ref('')
const endDate = ref('')

function loadData() {
  ledger.filter = { startDate: startDate.value || undefined, endDate: endDate.value || undefined }
  ledger.fetchEntries()
}

onMounted(() => loadData())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.filter-row { display: flex; gap: 8px; margin-bottom: 16px; }
.filter-btn { background: #16213e; padding: 8px 12px; border-radius: 8px; color: #d0d0e0; font-size: 13px; display: inline-block; }
.bill-item { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #2a2a4e; }
.bill-category { color: #d0d0e0; }
.bill-date { color: #555; font-size: 11px; display: block; margin-top: 2px; }
.bill-expense { color: #f56c6c; font-weight: 600; }
.bill-income { color: #67c23a; font-weight: 600; }
.empty { text-align: center; color: #909399; padding: 48px; }
</style>
