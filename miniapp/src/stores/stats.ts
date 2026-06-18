import { defineStore } from 'pinia'
import { ref } from 'vue'
import { analyticsApi, type MonthlyStatsResponse } from '@pfm/api-client'

export const useStatsStore = defineStore('stats', () => {
  const monthly = ref<MonthlyStatsResponse | null>(null)
  const loading = ref(false)

  async function fetchMonthly(yearMonth: string) {
    loading.value = true
    try { monthly.value = await analyticsApi.getMonthlyStats(yearMonth) }
    finally { loading.value = false }
  }

  return { monthly, loading, fetchMonthly }
})
