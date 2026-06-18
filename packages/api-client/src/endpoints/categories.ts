import { get, post, put, del } from '../client'
import type { CategoryResponse, CreateCategoryRequest, UpdateCategoryRequest } from '../types'

export function listCategories() { return get<CategoryResponse[]>('/categories') }
export function createCategory(data: CreateCategoryRequest) { return post<CategoryResponse>('/categories', data) }
export function updateCategory(id: number, data: UpdateCategoryRequest) { return put<CategoryResponse>(`/categories/${id}`, data) }
export function deleteCategory(id: number) { return del<void>(`/categories/${id}`) }
