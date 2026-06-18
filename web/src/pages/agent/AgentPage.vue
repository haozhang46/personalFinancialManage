<template>
  <div class="agent-page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card><template #header>财务分析建议</template>
          <div v-if="store.highlights.length > 0"><el-tag v-for="(h, i) in store.highlights" :key="i" style="margin:4px" type="info">{{ h }}</el-tag></div>
          <el-empty v-else description="暂无分析数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card><template #header>待确认操作</template>
          <div v-if="store.confirmations.length > 0">
            <div v-for="c in store.confirmations" :key="c.id" style="display:flex;justify-content:space-between;align-items:center;padding:12px 0;border-bottom:1px solid #333">
              <span>{{ c.description }}</span>
              <div><el-button size="small" type="success" @click="store.approve(c.id)">确认</el-button><el-button size="small" type="danger" @click="store.reject(c.id)">拒绝</el-button></div>
            </div>
          </div>
          <el-empty v-else description="暂无待确认项" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useAgentStore } from '@/stores/agent'

const store = useAgentStore()
onMounted(() => { store.fetchContext(); store.fetchConfirmations() })
</script>
