<template>
  <div class="categories-page">
    <el-card>
      <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>分类管理</span><el-button type="primary" size="small" @click="openDialog()">新增分类</el-button></div></template>
      <el-table :data="store.categories" v-loading="store.loading" stripe size="small">
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="type" label="类型" width="100"><template #default="{ row }"><el-tag :type="row.type === 'EXPENSE' ? 'danger' : 'success'" size="small">{{ row.type === 'EXPENSE' ? '支出' : '收入' }}</el-tag></template></el-table-column>
        <el-table-column prop="icon" label="图标" width="80" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="150"><template #default="{ row }"><el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button><el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.type"><el-radio value="EXPENSE">支出</el-radio><el-radio value="INCOME">收入</el-radio></el-radio-group></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSave">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useCategoryStore } from '@/stores/category'

const store = useCategoryStore()
const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive({ name: '', type: 'EXPENSE' as string, icon: '', sortOrder: 0 })

function openDialog(row?: any) {
  if (row) { editing.value = row; form.name = row.name; form.type = row.type; form.icon = row.icon; form.sortOrder = row.sortOrder }
  else { editing.value = null; form.name = ''; form.type = 'EXPENSE'; form.icon = ''; form.sortOrder = 0 }
  dialogVisible.value = true
}

async function handleSave() {
  if (editing.value) await store.update(editing.value.id, { ...form })
  else await store.create({ ...form, sortOrder: form.sortOrder })
  dialogVisible.value = false; ElMessage.success('保存成功')
}

async function handleDelete(row: any) {
  try { await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' }); await store.remove(row.id); ElMessage.success('已删除') }
  catch { /* cancelled */ }
}

onMounted(() => store.fetchAll())
</script>
