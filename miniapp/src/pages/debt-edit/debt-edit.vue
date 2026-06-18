<template>
  <view class="page">
    <view v-for="d in store.debts" :key="d.id" class="debt-card">
      <view class="debt-header">
        <text class="debt-name">{{ d.name }}</text>
        <text :class="d.type === 'BORROW' ? 'tag-borrow' : 'tag-lend'">{{ d.type === 'BORROW' ? '借入' : '借出' }}</text>
      </view>
      <text class="debt-info">本金 ¥{{ d.principal }} | 剩余 ¥{{ d.remainingPrincipal }} | 已还 ¥{{ d.totalRepaid }}</text>
    </view>

    <button @tap="showCreate = !showCreate" class="toggle-btn">{{ showCreate ? '取消' : '新增债务' }}</button>

    <view v-if="showCreate" class="add-form">
      <view class="type-toggle"><view :class="['type-btn', form.type === 'BORROW' && 'active']" @tap="form.type = 'BORROW'">借入</view><view :class="['type-btn', form.type === 'LEND' && 'active']" @tap="form.type = 'LEND'">借出</view></view>
      <input v-model="form.name" placeholder="名称" class="input" placeholder-style="color:#555" />
      <input v-model="form.principal" placeholder="本金" type="digit" class="input" placeholder-style="color:#555" />
      <input v-model="form.interestRate" placeholder="年利率(%)" type="digit" class="input" placeholder-style="color:#555" />
      <input v-model="form.installment" placeholder="每期还款" type="digit" class="input" placeholder-style="color:#555" />
      <button @tap="handleCreate" class="add-btn">保存</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useDebtStore } from '@/stores/debt'

const store = useDebtStore()
const showCreate = ref(false)
const form = reactive({ type: 'BORROW' as string, name: '', principal: '', interestRate: '0', installment: '' })

async function handleCreate() {
  if (!form.name || !form.principal || !form.installment) { uni.showToast({ title: '请填写完整', icon: 'none' }); return }
  await store.create({ type: form.type as 'BORROW' | 'LEND', name: form.name, principal: form.principal, interestRate: parseFloat(form.interestRate) || 0, installment: form.installment, startDate: new Date().toISOString().substring(0, 10) })
  showCreate.value = false
  form.name = ''; form.principal = ''; form.interestRate = '0'; form.installment = ''
  uni.showToast({ title: '已创建', icon: 'success' })
}

onMounted(() => store.fetchAll())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.debt-card { background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 12px; }
.debt-header { display: flex; justify-content: space-between; margin-bottom: 8px; }
.debt-name { font-size: 16px; font-weight: 600; color: #fff; }
.tag-borrow { background: #e6a23c; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
.tag-lend { background: #909399; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
.debt-info { font-size: 13px; color: #a0a0b0; display: block; }
.toggle-btn { margin-top: 12px; background: #409eff; color: #fff; border: none; }
.add-form { margin-top: 16px; background: #16213e; padding: 16px; border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
.input { padding: 12px; background: #0f0f23; border-radius: 8px; color: #fff; }
.type-toggle { display: flex; gap: 8px; }
.type-btn { flex: 1; text-align: center; padding: 8px; border-radius: 8px; background: #0f0f23; color: #a0a0b0; }
.type-btn.active { background: #409eff; color: #fff; }
.add-btn { background: #409eff; color: #fff; border: none; }
</style>
