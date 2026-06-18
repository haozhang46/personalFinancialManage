export interface BudgetRequest {
  yearMonth: string
  category?: string
  amount: string
}

export interface BudgetResponse {
  id: number
  yearMonth: string
  category?: string
  amount: string
}

export interface BudgetStatusResponse {
  yearMonth: string
  budgets: Array<{
    category?: string
    budgetAmount: string
    actualAmount: string
    percentage: number
  }>
  totalBudget: string
  totalActual: string
}
