import { get, post } from '../client'
import type { AgentContextResponse, AgentConfirmationResponse } from '../types'

export function getContext(startDate: string, endDate: string) { return get<AgentContextResponse>(`/agent/context?startDate=${startDate}&endDate=${endDate}`) }
export function getConfirmations() { return get<AgentConfirmationResponse[]>('/agent/confirmations') }
export function approveConfirmation(id: number) { return post<void>(`/agent/confirmations/${id}/approve`) }
export function rejectConfirmation(id: number) { return post<void>(`/agent/confirmations/${id}/reject`) }
