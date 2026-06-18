export interface AgentContextResponse {
  period: { startDate: string; endDate: string }
  highlights: string[]
  dailySnapshots: Array<{
    date: string
    incomeTotal: string
    expenseTotal: string
    topCategories: Array<{ category: string; amount: string }>
  }>
  budgetStatus: {
    totalBudget: string
    totalSpent: string
    remaining: string
  }
  debts: Array<{
    name: string
    remainingPrincipal: string
    monthlyPayment: string
  }>
}

export interface AgentConfirmationResponse {
  id: number
  type: string
  description: string
  payload: Record<string, unknown>
  createdAt: string
}
