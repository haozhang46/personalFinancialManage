import { post } from '../client'
import type { RegisterRequest, LoginRequest, AuthResponse } from '../types'

export function register(data: RegisterRequest) {
  return post<AuthResponse>('/auth/register', data)
}

export function login(data: LoginRequest) {
  return post<AuthResponse>('/auth/login', data)
}
