<template>
  <view class="page">
    <view class="type-toggle">
      <view :class="['toggle-item', entryType === 'EXPENSE' && 'active-expense']" @tap="entryType = 'EXPENSE'">支出</view>
      <view :class="['toggle-item', entryType === 'INCOME' && 'active-income']" @tap="entryType = 'INCOME'">收入</view>
    </view>

    <view class="amount-display">
      <text class="currency">¥</text>
      <text class="amount">{{ displayAmount }}</text>
    </view>

    <view class="category-grid">
      <view v-for="cat in filteredCategories" :key="cat.id" :class="['cat-item', selectedCategory === cat.name && 'cat-selected']" @tap="selectedCategory = cat.name">
        <text class="cat-icon">{{ cat.icon || '📋' }}</text>
        <text class="cat-name">{{ cat.name }}</text>
      </view>
    </view>

    <view class="numpad">
      <view v-for="n in numpadKeys" :key="n" class="numpad-key" @tap="handleKey(n)">
        <text>{{ n }}</text>
      </view>
    </view>

    <input class="note-input" v-model="note" placeholder="添加备注..." placeholder-style="color:#555" />
    <button class="submit-btn" @tap="submitEntry">记一笔</button>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useLedgerStore } from '@/stores/ledger'
import { useCategoryStore } from '@/stores/category'

const ledger = useLedgerStore()
const categoryStore = useCategoryStore()

const entryType = ref<'EXPENSE' | 'INCOME'>('EXPENSE')
const amountStr = ref('')
const selectedCategory = ref('餐饮')
const note = ref('')
const numpadKeys = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '.', '0', '⌫']

const displayAmount = computed(() => amountStr.value || '0.00')
const filteredCategories = computed(() => categoryStore.categories.filter(c => c.type === entryType.value))

function handleKey(n: string) {
  if (n === '⌫') { amountStr.value = amountStr.value.slice(0, -1); return }
  if (n === '.' && amountStr.value.includes('.')) return
  if (amountStr.value.includes('.') && amountStr.value.split('.')[1].length >= 2) return
  amountStr.value += n
  if (amountStr.value === '.') amountStr.value = '0.'
}

async function submitEntry() {
  const amount = parseFloat(amountStr.value)
  if (!amount || amount <= 0) { uni.showToast({ title: '请输入金额', icon: 'none' }); return }
  try {
    await ledger.create({ entryDate: new Date().toISOString().substring(0, 10), entryType: entryType.value, amount: amount.toFixed(2), category: selectedCategory.value, note: note.value || undefined })
    amountStr.value = ''; note.value = ''
    uni.showToast({ title: '已记录', icon: 'success' })
  } catch { uni.showToast({ title: '记录失败', icon: 'error' }) }
}

onMounted(() => categoryStore.fetchAll())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.type-toggle { display: flex; margin-bottom: 24px; }
.toggle-item { flex: 1; text-align: center; padding: 12px; color: #a0a0b0; border-bottom: 2px solid transparent; }
.active-expense { color: #f56c6c; border-color: #f56c6c; }
.active-income { color: #67c23a; border-color: #67c23a; }
.amount-display { text-align: center; margin-bottom: 24px; }
.currency { font-size: 24px; color: #a0a0b0; }
.amount { font-size: 36px; font-weight: 700; color: #fff; }
.category-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; margin-bottom: 16px; }
.cat-item { text-align: center; padding: 12px 4px; background: #16213e; border-radius: 8px; color: #d0d0e0; }
.cat-selected { background: #409eff; color: #fff; }
.cat-icon { font-size: 20px; display: block; }
.cat-name { font-size: 11px; margin-top: 2px; display: block; }
.numpad { display: grid; grid-template-columns: repeat(3, 1fr); gap: 4px; margin-bottom: 16px; }
.numpad-key { text-align: center; padding: 16px; background: #16213e; border-radius: 8px; color: #fff; font-size: 18px; }
.note-input { width: 100%; padding: 12px; background: #16213e; border-radius: 8px; color: #fff; margin-bottom: 16px; box-sizing: border-box; }
.submit-btn { width: 100%; padding: 14px; background: #409eff; color: #fff; border: none; border-radius: 8px; font-size: 16px; }
</style>
