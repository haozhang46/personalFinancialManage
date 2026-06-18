import { get, post, put } from '../client'
import type { DebtResponse, CreateDebtRequest, RepaymentRequest, RepaymentResponse } from '../types'

export function listDebts() { return get<DebtResponse[]>('/debts') }
export function createDebt(data: CreateDebtRequest) { return post<DebtResponse>('/debts', data) }
export function updateDebt(id: number, data: Partial<CreateDebtRequest>) { return put<DebtResponse>(`/debts/${id}`, data) }
export function addRepayment(debtId: number, data: RepaymentRequest) { return post<RepaymentResponse>(`/debts/${debtId}/repayments`, data) }
export function listRepayments(debtId: number) { return get<RepaymentResponse[]>(`/debts/${debtId}/repayments`) }
