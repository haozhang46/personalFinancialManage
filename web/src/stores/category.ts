import { defineStore } from 'pinia'
import { ref } from 'vue'
import { categoriesApi, type CategoryResponse, type CreateCategoryRequest } from '@pfm/api-client'

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<CategoryResponse[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try { categories.value = await categoriesApi.listCategories() }
    finally { loading.value = false }
  }

  async function create(data: CreateCategoryRequest) { await categoriesApi.createCategory(data); await fetchAll() }
  async function update(id: number, data: { name?: string; icon?: string; sortOrder?: number }) { await categoriesApi.updateCategory(id, data); await fetchAll() }
  async function remove(id: number) { await categoriesApi.deleteCategory(id); await fetchAll() }

  return { categories, loading, fetchAll, create, update, remove }
})
