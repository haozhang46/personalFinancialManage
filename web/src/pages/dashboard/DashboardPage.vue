<template>
  <div class="dashboard">
    <el-row :gutter="16" class="summary-cards">
      <el-col :span="8"><el-card shadow="hover"><div class="card-label">本月收入</div><div class="card-value income">¥{{ income }}</div></el-card></el-col>
      <el-col :span="8"><el-card shadow="hover"><div class="card-label">本月支出</div><div class="card-value expense">¥{{ expense }}</div></el-card></el-col>
      <el-col :span="8"><el-card shadow="hover"><div class="card-label">本月结余</div><div class="card-value" :class="net >= 0 ? 'income' : 'expense'">¥{{ Math.abs(net).toFixed(2) }}</div></el-card></el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card><template #header>月度收支趋势</template><v-chart :option="trendOption" style="height:300px" autoresize /></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><template #header>支出分类占比</template><v-chart :option="pieOption" style="height:300px" autoresize /></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'
import { useAnalyticsStore } from '@/stores/analytics'

use([BarChart, PieChart, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const analytics = useAnalyticsStore()

const income = computed(() => analytics.monthlyStats?.incomeTotal || '0')
const expense = computed(() => analytics.monthlyStats?.expenseTotal || '0')
const net = computed(() => parseFloat(income.value) - parseFloat(expense.value))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: analytics.monthlyStats?.dailyBreakdown?.map(d => d.date) || [] },
  yAxis: { type: 'value' },
  series: [
    { name: '收入', type: 'bar', data: analytics.monthlyStats?.dailyBreakdown?.map(d => parseFloat(d.income)) || [], itemStyle: { color: '#67c23a' } },
    { name: '支出', type: 'bar', data: analytics.monthlyStats?.dailyBreakdown?.map(d => parseFloat(d.expense)) || [], itemStyle: { color: '#f56c6c' } },
  ],
}))

const pieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{ type: 'pie', radius: ['40%', '70%'], data: analytics.monthlyStats?.topCategories?.map(c => ({ name: c.category, value: parseFloat(c.amount) })) || [] }],
}))

onMounted(() => {
  const now = new Date()
  analytics.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
})
</script>

<style scoped>
.summary-cards { margin-bottom: 16px; }
.card-label { font-size: 14px; color: #909399; margin-bottom: 8px; }
.card-value { font-size: 28px; font-weight: 700; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
</style>
