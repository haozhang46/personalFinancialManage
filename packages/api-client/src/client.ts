const BASE_URL = '/api'

let tokenGetter: (() => string | null) = () => null

export function setTokenGetter(fn: () => string | null) {
  tokenGetter = fn
}

export class ApiError extends Error {
  constructor(
    public status: number,
    public code: string,
    message: string,
    public details?: string[]
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  const token = tokenGetter()
  if (token) headers['Authorization'] = `Bearer ${token}`

  const res = await fetch(`${BASE_URL}${path}`, {
    method, headers,
    body: body ? JSON.stringify(body) : undefined,
  })

  if (res.status === 401) {
    window.location.href = '/login'
    throw new ApiError(401, 'UNAUTHORIZED', 'Token expired or invalid')
  }

  if (!res.ok) {
    const err = await res.json().catch(() => ({}))
    throw new ApiError(res.status, err.code || 'UNKNOWN', err.message || 'Request failed', err.details)
  }

  return res.json()
}

export function get<T>(path: string, params?: Record<string, string>): Promise<T> {
  const query = params ? '?' + new URLSearchParams(params).toString() : ''
  return request<T>('GET', path + query)
}

export function post<T>(path: string, body?: unknown): Promise<T> {
  return request<T>('POST', path, body)
}

export function put<T>(path: string, body?: unknown): Promise<T> {
  return request<T>('PUT', path, body)
}

export function del<T>(path: string): Promise<T> {
  return request<T>('DELETE', path)
}

export function upload<T>(path: string, formData: FormData): Promise<T> {
  const headers: Record<string, string> = {}
  const token = tokenGetter()
  if (token) headers['Authorization'] = `Bearer ${token}`
  return fetch(`${BASE_URL}${path}`, { method: 'POST', headers, body: formData }).then((res) => {
    if (!res.ok) throw new ApiError(res.status, 'ERROR', 'Upload failed')
    return res.json()
  })
}
