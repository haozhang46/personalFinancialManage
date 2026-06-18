export interface CategoryResponse {
  id: number
  name: string
  type: 'INCOME' | 'EXPENSE'
  icon: string
  sortOrder: number
}

export interface CreateCategoryRequest {
  name: string
  type: 'INCOME' | 'EXPENSE'
  icon: string
  sortOrder?: number
}

export interface UpdateCategoryRequest {
  name?: string
  icon?: string
  sortOrder?: number
}
