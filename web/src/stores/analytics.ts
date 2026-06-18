import { defineStore } from 'pinia'
import { ref } from 'vue'
import { analyticsApi, type MonthlyStatsResponse } from '@pfm/api-client'

export const useAnalyticsStore = defineStore('analytics', () => {
  const monthlyStats = ref<MonthlyStatsResponse | null>(null)
  const loading = ref(false)

  async function fetchMonthly(yearMonth: string) {
    loading.value = true
    try { monthlyStats.value = await analyticsApi.getMonthlyStats(yearMonth) }
    finally { loading.value = false }
  }

  return { monthlyStats, loading, fetchMonthly }
})
