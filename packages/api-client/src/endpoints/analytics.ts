import { get } from '../client'
import type { DailyStatsResponse, MonthlyStatsResponse } from '../types'

export function getDailyStats(date: string) { return get<DailyStatsResponse>(`/analytics/daily?date=${date}`) }
export function getMonthlyStats(yearMonth: string) { return get<MonthlyStatsResponse>(`/analytics/monthly?yearMonth=${yearMonth}`) }
