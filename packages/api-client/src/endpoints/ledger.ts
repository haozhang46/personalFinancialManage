import { get, post, put, del } from '../client'
import type { CreateLedgerEntryRequest, LedgerEntryResponse, LedgerEntryFilter } from '../types'

export function listEntries(filter: LedgerEntryFilter) {
  const params: Record<string, string> = {}
  if (filter.startDate) params.startDate = filter.startDate
  if (filter.endDate) params.endDate = filter.endDate
  if (filter.category) params.category = filter.category
  if (filter.entryType) params.entryType = filter.entryType
  if (filter.page != null) params.page = String(filter.page)
  if (filter.size != null) params.size = String(filter.size)
  return get<{ items: LedgerEntryResponse[]; total: number }>('/ledger/entries', params)
}

export function createEntry(data: CreateLedgerEntryRequest) {
  return post<LedgerEntryResponse>('/ledger/entries', data)
}

export function updateEntry(id: number, data: Partial<CreateLedgerEntryRequest>) {
  return put<LedgerEntryResponse>(`/ledger/entries/${id}`, data)
}

export function deleteEntry(id: number) {
  return del<void>(`/ledger/entries/${id}`)
}
