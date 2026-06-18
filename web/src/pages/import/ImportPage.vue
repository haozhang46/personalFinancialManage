<template>
  <div class="import-page">
    <el-card>
      <template #header>微信账单导入</template>
      <el-upload drag :auto-upload="false" :on-change="handleFileChange" accept=".csv">
        <el-icon :size="48"><UploadFilled /></el-icon>
        <div style="color:#909399;font-size:14px;margin-top:8px">将微信账单 CSV 文件拖拽或点击上传</div>
      </el-upload>
      <el-button type="primary" :disabled="!file" @click="handleUpload" :loading="uploading" style="margin-top:12px">开始导入</el-button>
      <el-alert v-if="lastJob" :title="'导入任务 #' + lastJob.id" :description="'状态: ' + statusText(lastJob.status) + ' | 导入 ' + lastJob.importedRows + '/' + lastJob.totalRows + ' 条'" :type="lastJob.status === 'FAILED' ? 'error' : lastJob.status === 'DONE' ? 'success' : 'info'" show-icon style="margin-top:16px" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { importsApi, type ImportJobResponse } from '@pfm/api-client'
import { ElMessage } from 'element-plus'

const file = ref<File | null>(null)
const uploading = ref(false)
const lastJob = ref<ImportJobResponse | null>(null)

function handleFileChange(f: any) { file.value = f.raw }
function statusText(s: string) {
  const map: Record<string, string> = { QUEUED: '排队中', PROCESSING: '处理中', DONE: '完成', FAILED: '失败' }
  return map[s] || s
}

async function handleUpload() {
  if (!file.value) return
  uploading.value = true
  try { lastJob.value = await importsApi.uploadWeChatCsv(file.value); ElMessage.success('文件已提交') }
  catch (e: any) { ElMessage.error(e.message || '导入失败') }
  finally { uploading.value = false }
}
</script>
