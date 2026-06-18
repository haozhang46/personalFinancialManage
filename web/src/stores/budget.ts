import { defineStore } from 'pinia'
import { ref } from 'vue'
import { budgetsApi, type BudgetResponse, type BudgetStatusResponse } from '@pfm/api-client'

export const useBudgetStore = defineStore('budget', () => {
  const budgets = ref<BudgetResponse[]>([])
  const status = ref<BudgetStatusResponse | null>(null)
  const loading = ref(false)

  async function fetchBudgets(yearMonth: string) {
    loading.value = true
    try { budgets.value = await budgetsApi.getBudgets(yearMonth) }
    finally { loading.value = false }
  }

  async function fetchStatus(yearMonth: string) {
    loading.value = true
    try { status.value = await budgetsApi.getBudgetStatus(yearMonth) }
    finally { loading.value = false }
  }

  async function set(yearMonth: string, category: string | undefined, amount: string) {
    await budgetsApi.setBudget({ yearMonth, category, amount })
    await fetchStatus(yearMonth)
  }

  return { budgets, status, loading, fetchBudgets, fetchStatus, set }
})
