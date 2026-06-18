import { defineStore } from 'pinia'
import { ref } from 'vue'
import { budgetsApi, type BudgetStatusResponse } from '@pfm/api-client'

export const useBudgetStore = defineStore('budget', () => {
  const status = ref<BudgetStatusResponse | null>(null)
  const loading = ref(false)

  async function fetchStatus(yearMonth: string) {
    loading.value = true
    try { status.value = await budgetsApi.getBudgetStatus(yearMonth) }
    finally { loading.value = false }
  }

  async function set(yearMonth: string, category: string | undefined, amount: string) {
    await budgetsApi.setBudget({ yearMonth, category, amount })
    await fetchStatus(yearMonth)
  }

  return { status, loading, fetchStatus, set }
})
