import { defineStore } from 'pinia'
import { ref } from 'vue'
import { agentApi, type AgentConfirmationResponse } from '@pfm/api-client'

export const useAgentStore = defineStore('agent', () => {
  const highlights = ref<string[]>([])
  const confirmations = ref<AgentConfirmationResponse[]>([])
  const loading = ref(false)

  async function fetchContext() {
    loading.value = true
    try {
      const now = new Date()
      const start = `${now.getFullYear()}-01-01`
      const end = now.toISOString().substring(0, 10)
      const ctx = await agentApi.getContext(start, end)
      highlights.value = ctx.highlights
    } finally { loading.value = false }
  }

  async function fetchConfirmations() {
    confirmations.value = await agentApi.getConfirmations()
  }

  async function approve(id: number) { await agentApi.approveConfirmation(id); confirmations.value = confirmations.value.filter(c => c.id !== id) }
  async function reject(id: number) { await agentApi.rejectConfirmation(id); confirmations.value = confirmations.value.filter(c => c.id !== id) }

  return { highlights, confirmations, loading, fetchContext, fetchConfirmations, approve, reject }
})
