import { get, post } from '../client'
import type { BudgetRequest, BudgetResponse, BudgetStatusResponse } from '../types'

export function getBudgets(yearMonth: string) { return get<BudgetResponse[]>(`/budgets?yearMonth=${yearMonth}`) }
export function setBudget(data: BudgetRequest) { return post<BudgetResponse>('/budgets', data) }
export function getBudgetStatus(yearMonth: string) { return get<BudgetStatusResponse>(`/budgets/status?yearMonth=${yearMonth}`) }
