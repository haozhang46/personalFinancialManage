<template>
  <view class="page">
    <view v-for="cat in store.categories" :key="cat.id" class="cat-row">
      <text>{{ cat.icon || '📋' }} {{ cat.name }}</text>
      <text class="cat-type">{{ cat.type === 'EXPENSE' ? '支出' : '收入' }}</text>
      <button size="mini" @tap="store.remove(cat.id)" style="background:#f56c6c;color:#fff;border:none;">删除</button>
    </view>

    <view class="add-form">
      <input v-model="form.name" placeholder="分类名" class="input" placeholder-style="color:#555" />
      <view class="type-toggle"><view :class="['type-btn', form.type === 'EXPENSE' && 'active']" @tap="form.type = 'EXPENSE'">支出</view><view :class="['type-btn', form.type === 'INCOME' && 'active']" @tap="form.type = 'INCOME'">收入</view></view>
      <input v-model="form.icon" placeholder="图标(emoji)" class="input" placeholder-style="color:#555" />
      <button @tap="handleAdd" class="add-btn">新增分类</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useCategoryStore } from '@/stores/category'

const store = useCategoryStore()
const form = reactive({ name: '', type: 'EXPENSE' as string, icon: '' })

async function handleAdd() {
  if (!form.name) { uni.showToast({ title: '请输入名称', icon: 'none' }); return }
  await store.create({ ...form, sortOrder: 0 })
  form.name = ''; form.icon = ''
  uni.showToast({ title: '已添加', icon: 'success' })
}

onMounted(() => store.fetchAll())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.cat-row { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #2a2a4e; }
.cat-type { color: #a0a0b0; font-size: 12px; }
.add-form { margin-top: 24px; background: #16213e; padding: 16px; border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
.input { padding: 12px; background: #0f0f23; border-radius: 8px; color: #fff; }
.type-toggle { display: flex; gap: 8px; }
.type-btn { flex: 1; text-align: center; padding: 8px; border-radius: 8px; background: #0f0f23; color: #a0a0b0; }
.type-btn.active { background: #409eff; color: #fff; }
.add-btn { background: #409eff; color: #fff; border: none; }
</style>
