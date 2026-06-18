export interface CreateLedgerEntryRequest {
  entryDate: string
  entryType: 'INCOME' | 'EXPENSE'
  amount: string
  category: string
  merchantName?: string
  paymentChannel?: string
  note?: string
}

export interface LedgerEntryResponse {
  id: number
  userId: number
  entryDate: string
  entryType: 'INCOME' | 'EXPENSE'
  amount: string
  category: string
  merchantName?: string
  paymentChannel?: string
  sourceType: 'MANUAL' | 'WECHAT_CSV' | 'AGENT'
  note?: string
  createdAt: string
}

export interface LedgerEntryFilter {
  startDate?: string
  endDate?: string
  category?: string
  entryType?: 'INCOME' | 'EXPENSE'
  page?: number
  size?: number
}
