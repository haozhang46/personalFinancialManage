import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ledgerApi, type LedgerEntryResponse, type LedgerEntryFilter, type CreateLedgerEntryRequest } from '@pfm/api-client'

export const useLedgerStore = defineStore('ledger', () => {
  const entries = ref<LedgerEntryResponse[]>([])
  const total = ref(0)
  const filter = ref<LedgerEntryFilter>({ page: 1, size: 20 })
  const loading = ref(false)

  async function fetchEntries() {
    loading.value = true
    try {
      const res = await ledgerApi.listEntries(filter.value)
      entries.value = res.items; total.value = res.total
    } finally { loading.value = false }
  }

  async function create(data: CreateLedgerEntryRequest) { await ledgerApi.createEntry(data); await fetchEntries() }
  async function update(id: number, data: Partial<CreateLedgerEntryRequest>) { await ledgerApi.updateEntry(id, data); await fetchEntries() }
  async function remove(id: number) { await ledgerApi.deleteEntry(id); await fetchEntries() }

  return { entries, total, filter, loading, fetchEntries, create, update, remove }
})
