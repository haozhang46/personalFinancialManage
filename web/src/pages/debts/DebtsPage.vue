<template>
  <div class="debts-page">
    <el-card>
      <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>债务管理</span><el-button type="primary" size="small" @click="openCreateDialog">新增债务</el-button></div></template>
      <el-table :data="store.debts" v-loading="store.loading" stripe size="small">
        <el-table-column prop="type" label="类型" width="80"><template #default="{ row }"><el-tag :type="row.type === 'BORROW' ? 'warning' : 'info'" size="small">{{ row.type === 'BORROW' ? '借入' : '借出' }}</el-tag></template></el-table-column>
        <el-table-column prop="name" label="名称" width="150" />
        <el-table-column prop="principal" label="本金" align="right" />
        <el-table-column prop="interestRate" label="年利率(%)" width="100" />
        <el-table-column prop="installment" label="每期还款" align="right" />
        <el-table-column prop="remainingPrincipal" label="剩余本金" align="right" />
        <el-table-column prop="totalRepaid" label="已还" align="right" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'warning' : 'success'" size="small">{{ row.status === 'ACTIVE' ? '进行中' : '已还清' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="100"><template #default="{ row }"><el-button v-if="row.status === 'ACTIVE'" text type="primary" size="small" @click="openRepaymentDialog(row)">还款</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="createVisible" title="新增债务" width="500px">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="类型"><el-radio-group v-model="createForm.type"><el-radio value="BORROW">借入</el-radio><el-radio value="LEND">借出</el-radio></el-radio-group></el-form-item>
        <el-form-item label="名称"><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item label="本金"><el-input-number v-model="createForm.principal" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="年利率(%)"><el-input-number v-model="createForm.interestRate" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="每期还款"><el-input-number v-model="createForm.installment" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="起始日期"><el-date-picker v-model="createForm.startDate" type="date" style="width:100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="createForm.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="createVisible = false">取消</el-button><el-button type="primary" @click="handleCreate" :loading="saving">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="repayVisible" title="记录还款" width="400px">
      <el-form :model="repayForm" label-width="80px">
        <el-form-item label="金额"><el-input-number v-model="repayForm.amount" :precision="2" :min="0.01" style="width:100%" /></el-form-item>
        <el-form-item label="日期"><el-date-picker v-model="repayForm.paymentDate" type="date" style="width:100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="repayForm.note" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="repayVisible = false">取消</el-button><el-button type="primary" @click="handleRepay" :loading="saving">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useDebtStore } from '@/stores/debt'

const store = useDebtStore()
const saving = ref(false)
const createVisible = ref(false)
const repayVisible = ref(false)
const selectedDebt = ref<any>(null)

const createForm = reactive({ type: 'BORROW' as string, name: '', principal: 0, interestRate: 0, installment: 0, startDate: new Date(), note: '' })
const repayForm = reactive({ amount: 0, paymentDate: new Date(), note: '' })

function openCreateDialog() { createForm.type = 'BORROW'; createForm.name = ''; createForm.principal = 0; createForm.interestRate = 0; createForm.installment = 0; createForm.startDate = new Date(); createForm.note = ''; createVisible.value = true }
function openRepaymentDialog(debt: any) { selectedDebt.value = debt; repayForm.amount = parseFloat(debt.installment); repayForm.paymentDate = new Date(); repayForm.note = ''; repayVisible.value = true }

async function handleCreate() {
  saving.value = true
  try { await store.create({ type: createForm.type as 'BORROW' | 'LEND', name: createForm.name, principal: createForm.principal.toFixed(2), interestRate: createForm.interestRate, installment: createForm.installment.toFixed(2), startDate: createForm.startDate.toISOString().substring(0, 10), note: createForm.note || undefined }); createVisible.value = false; ElMessage.success('已创建') }
  finally { saving.value = false }
}

async function handleRepay() {
  saving.value = true
  try { await store.addRepayment(selectedDebt.value.id, { amount: repayForm.amount.toFixed(2), paymentDate: repayForm.paymentDate.toISOString().substring(0, 10), note: repayForm.note || undefined }); repayVisible.value = false; ElMessage.success('还款已记录') }
  finally { saving.value = false }
}

onMounted(() => store.fetchAll())
</script>
