export type DebtType = 'BORROW' | 'LEND'
export type DebtStatus = 'ACTIVE' | 'PAID_OFF'

export interface DebtResponse {
  id: number
  type: DebtType
  name: string
  principal: string
  interestRate: number
  installment: string
  startDate: string
  endDate?: string
  status: DebtStatus
  note?: string
  remainingPrincipal: string
  totalRepaid: string
}

export interface CreateDebtRequest {
  type: DebtType
  name: string
  principal: string
  interestRate?: number
  installment: string
  startDate: string
  endDate?: string
  note?: string
}

export interface RepaymentRequest {
  amount: string
  paymentDate: string
  note?: string
}

export interface RepaymentResponse {
  id: number
  amount: string
  paymentDate: string
  note?: string
  createdAt: string
}
