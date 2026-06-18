<template>
  <div class="ledger-page">
    <el-card>
      <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>账单管理</span><el-button type="primary" @click="openCreateDialog">新增账单</el-button></div></template>

      <div style="display:flex;gap:12px;margin-bottom:16px;flex-wrap:wrap">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" size="small" />
        <el-select v-model="ledger.filter.value.entryType" placeholder="类型" clearable size="small" style="width:120px" @change="ledger.fetchEntries()">
          <el-option label="支出" value="EXPENSE" /><el-option label="收入" value="INCOME" />
        </el-select>
        <el-input v-model="ledger.filter.value.category" placeholder="分类" clearable size="small" style="width:150px" @change="ledger.fetchEntries()" />
        <el-button type="primary" size="small" @click="ledger.fetchEntries()">查询</el-button>
      </div>

      <el-table :data="ledger.entries" v-loading="ledger.loading" stripe size="small">
        <el-table-column prop="entryDate" label="日期" width="120" />
        <el-table-column prop="entryType" label="类型" width="80">
          <template #default="{ row }"><el-tag :type="row.entryType === 'EXPENSE' ? 'danger' : 'success'" size="small">{{ row.entryType === 'EXPENSE' ? '支出' : '收入' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }"><span :style="{ color: row.entryType === 'EXPENSE' ? '#f56c6c' : '#67c23a' }">¥{{ row.amount }}</span></template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商户" width="150" />
        <el-table-column prop="paymentChannel" label="支付方式" width="100" />
        <el-table-column prop="sourceType" label="来源" width="100" />
        <el-table-column prop="note" label="备注" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="ledger.filter.value.page" :total="ledger.total" :page-size="20" @current-change="ledger.fetchEntries" layout="prev, pager, next" style="margin-top:16px;justify-content:flex-end" small />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingEntry ? '编辑账单' : '新增账单'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="日期"><el-date-picker v-model="form.entryDate" type="date" style="width:100%" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.entryType"><el-radio value="EXPENSE">支出</el-radio><el-radio value="INCOME">收入</el-radio></el-radio-group></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :precision="2" :min="0.01" style="width:100%" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" placeholder="如：餐饮" /></el-form-item>
        <el-form-item label="商户"><el-input v-model="form.merchantName" placeholder="商户名" /></el-form-item>
        <el-form-item label="支付方式"><el-select v-model="form.paymentChannel" clearable style="width:100%"><el-option label="微信" value="WECHAT" /><el-option label="支付宝" value="ALIPAY" /><el-option label="现金" value="CASH" /><el-option label="银行卡" value="BANK_CARD" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSave" :loading="saving">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useLedgerStore } from '@/stores/ledger'

const ledger = useLedgerStore()
const dateRange = ref<any>(null)
const dialogVisible = ref(false)
const editingEntry = ref<any>(null)
const saving = ref(false)

interface FormData {
  entryDate: Date; entryType: 'EXPENSE' | 'INCOME'; amount: number
  category: string; merchantName: string; paymentChannel: string; note: string
}

const form = reactive<FormData>({
  entryDate: new Date(), entryType: 'EXPENSE', amount: 0,
  category: '', merchantName: '', paymentChannel: '', note: '',
})

function resetForm() {
  form.entryDate = new Date(); form.entryType = 'EXPENSE'; form.amount = 0
  form.category = ''; form.merchantName = ''; form.paymentChannel = ''; form.note = ''
  editingEntry.value = null
}

function openCreateDialog() { resetForm(); dialogVisible.value = true }
function openEditDialog(row: any) {
  editingEntry.value = row
  form.entryDate = new Date(row.entryDate); form.entryType = row.entryType; form.amount = parseFloat(row.amount)
  form.category = row.category; form.merchantName = row.merchantName || ''; form.paymentChannel = row.paymentChannel || ''; form.note = row.note || ''
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    const data = {
      entryDate: form.entryDate.toISOString().substring(0, 10),
      entryType: form.entryType,
      amount: form.amount.toFixed(2),
      category: form.category,
      merchantName: form.merchantName || undefined,
      paymentChannel: form.paymentChannel || undefined,
      note: form.note || undefined,
    }
    if (editingEntry.value) await ledger.update(editingEntry.value.id, data)
    else await ledger.create(data)
    dialogVisible.value = false
  } catch (e: any) { ElMessage.error(e.message || '保存失败') }
  finally { saving.value = false }
}

async function handleDelete(row: any) {
  try { await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' }); await ledger.remove(row.id); ElMessage.success('已删除') }
  catch { /* cancelled */ }
}

onMounted(() => ledger.fetchEntries())
</script>
