import { defineStore } from 'pinia'
import { ref } from 'vue'
import { debtsApi, type DebtResponse, type CreateDebtRequest } from '@pfm/api-client'

export const useDebtStore = defineStore('debt', () => {
  const debts = ref<DebtResponse[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try { debts.value = await debtsApi.listDebts() }
    finally { loading.value = false }
  }

  async function create(data: CreateDebtRequest) { await debtsApi.createDebt(data); await fetchAll() }
  async function addRepayment(debtId: number, data: { amount: string; paymentDate: string; note?: string }) { await debtsApi.addRepayment(debtId, data); await fetchAll() }

  return { debts, loading, fetchAll, create, addRepayment }
})
