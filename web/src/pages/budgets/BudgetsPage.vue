<template>
  <div class="budgets-page">
    <el-card>
      <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>预算管理</span><el-date-picker v-model="selectedMonth" type="month" size="small" @update:model-value="loadData" /></div></template>
      <div v-if="store.status" v-loading="store.loading">
        <div style="display:flex;gap:32px;font-size:16px;margin-bottom:16px"><span>总预算：<b>¥{{ store.status.totalBudget }}</b></span><span>已支出：<b>¥{{ store.status.totalActual }}</b></span></div>
        <el-table :data="store.status.budgets" stripe size="small">
          <el-table-column prop="category" label="分类"><template #default="{ row }">{{ row.category || '总预算' }}</template></el-table-column>
          <el-table-column prop="budgetAmount" label="预算金额" align="right" />
          <el-table-column prop="actualAmount" label="实际支出" align="right" />
          <el-table-column prop="percentage" label="进度" min-width="200"><template #default="{ row }"><el-progress :percentage="Math.min(row.percentage, 100)" :status="row.percentage > 100 ? 'exception' : row.percentage > 80 ? 'warning' : ''" /></template></el-table-column>
        </el-table>
        <el-button type="primary" style="margin-top:16px" size="small" @click="openSetDialog">设置预算</el-button>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="设置预算" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类"><el-input v-model="form.category" placeholder="留空则为总预算" /></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :precision="2" :min="0" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSet">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useBudgetStore } from '@/stores/budget'

const store = useBudgetStore()
const selectedMonth = ref(new Date())
const dialogVisible = ref(false)
const form = reactive({ category: '', amount: 0 })

function yearMonth() { const d = selectedMonth.value; return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}` }
function loadData() { store.fetchStatus(yearMonth()) }
function openSetDialog() { form.category = ''; form.amount = 0; dialogVisible.value = true }
async function handleSet() { await store.set(yearMonth(), form.category || undefined, form.amount.toFixed(2)); dialogVisible.value = false; ElMessage.success('预算已设置') }
onMounted(() => loadData())
</script>
