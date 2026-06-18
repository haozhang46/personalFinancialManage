<template>
  <view class="page">
    <picker mode="date" fields="month" :value="yearMonth" @change="(e: any) => { yearMonth = e.detail.value; loadData() }">
      <text class="month-picker">{{ yearMonth }}</text>
    </picker>

    <view v-if="store.status" class="budget-list">
      <view v-for="b in store.status.budgets" :key="b.category" class="budget-row">
        <text>{{ b.category || '总预算' }}</text>
        <view style="text-align:right"><text>预算 ¥{{ b.budgetAmount }}</text><text style="margin-left:16px">已用 ¥{{ b.actualAmount }}</text><text style="margin-left:8px;font-size:12px;color:#a0a0b0">{{ b.percentage }}%</text></view>
      </view>
    </view>

    <view class="add-form">
      <input v-model="form.category" placeholder="分类（留空为总预算）" class="input" placeholder-style="color:#555" />
      <input v-model="form.amount" placeholder="金额" type="digit" class="input" placeholder-style="color:#555" />
      <button @tap="handleAdd" class="add-btn">设置预算</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useBudgetStore } from '@/stores/budget'

const store = useBudgetStore()
const yearMonth = ref(new Date().toISOString().substring(0, 7))
const form = reactive({ category: '', amount: '' })

async function loadData() { store.fetchStatus(yearMonth.value) }

async function handleAdd() {
  if (!form.amount) { uni.showToast({ title: '请输入金额', icon: 'none' }); return }
  await store.set(yearMonth.value, form.category || undefined, form.amount)
  form.category = ''; form.amount = ''
  uni.showToast({ title: '已设置', icon: 'success' })
}

onMounted(() => loadData())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.month-picker { font-size: 16px; margin-bottom: 16px; display: block; }
.budget-list { background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 16px; }
.budget-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid #2a2a4e; }
.add-form { background: #16213e; padding: 16px; border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
.input { padding: 12px; background: #0f0f23; border-radius: 8px; color: #fff; }
.add-btn { background: #409eff; color: #fff; border: none; }
</style>
