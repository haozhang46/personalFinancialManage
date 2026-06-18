export interface DailyStatsResponse {
  date: string
  incomeTotal: string
  expenseTotal: string
  netCashflow: string
  topCategories: Array<{ category: string; amount: string }>
}

export interface MonthlyStatsResponse {
  yearMonth: string
  incomeTotal: string
  expenseTotal: string
  netCashflow: string
  topCategories: Array<{ category: string; amount: string }>
  dailyBreakdown: Array<{ date: string; income: string; expense: string }>
}
