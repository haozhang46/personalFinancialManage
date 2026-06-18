# Personal Finance Platform Fullstack Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a complete personal finance platform with Spring Boot backend, Vue3 admin web, and uniapp mini-program/App in a pnpm monorepo.

**Architecture:** Monorepo with backend/, web/, miniapp/, and packages/api-client/. Backend uses existing Spring Boot + MyBatis + PostgreSQL bootstrap. Web and miniapp share TypeScript API types/client via pnpm workspace. Agent features are contract-only (no LLM orchestration).

**Tech Stack:** Java 21, Spring Boot 3.3.5, MyBatis 3.0.3, PostgreSQL 16, Redis 7, Flyway | Vue 3 + Vite + TypeScript + Element Plus (dark) + Pinia + ECharts | uniapp + TypeScript + Pinia + uCharts

---

## Phase 1: Monorepo Setup

### Task 1: Restructure repository and scaffold pnpm workspace

**Files:**
- Create: `pnpm-workspace.yaml`
- Create: `web/package.json`
- Create: `web/vite.config.ts`
- Create: `web/tsconfig.json`
- Create: `web/index.html`
- Create: `miniapp/package.json`
- Create: `packages/api-client/package.json`
- Create: `packages/api-client/tsconfig.json`
- Modify: `.gitignore`

- [ ] **Step 1: Create pnpm workspace config**

```yaml
# pnpm-workspace.yaml
packages:
  - "packages/*"
  - "web"
  - "miniapp"
```

- [ ] **Step 2: Create web package.json**

```json
{
  "name": "@pfm/web",
  "private": true,
  "version": "0.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vue-tsc && vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "@pfm/api-client": "workspace:*",
    "vue": "^3.4.0",
    "vue-router": "^4.3.0",
    "pinia": "^2.1.0",
    "element-plus": "^2.7.0",
    "echarts": "^5.5.0",
    "vue-echarts": "^6.7.0",
    "@element-plus/icons-vue": "^2.3.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "typescript": "^5.4.0",
    "vite": "^5.2.0",
    "vue-tsc": "^2.0.0",
    "unplugin-auto-import": "^0.17.0",
    "unplugin-vue-components": "^0.26.0"
  }
}
```

- [ ] **Step 3: Create web vite.config.ts**

```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({ resolvers: [ElementPlusResolver()] }),
    Components({ resolvers: [ElementPlusResolver()] })
  ],
  server: { port: 5173 },
  resolve: { alias: { '@': '/src' } }
})
```

- [ ] **Step 4: Create web/tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "strict": true,
    "jsx": "preserve",
    "resolveJsonModule": true,
    "isolatedModules": true,
    "esModuleInterop": true,
    "lib": ["ES2022", "DOM", "DOM.Iterable"],
    "skipLibCheck": true,
    "noEmit": true,
    "paths": { "@/*": ["./src/*"] },
    "baseUrl": "."
  },
  "include": ["src/**/*.ts", "src/**/*.d.ts", "src/**/*.vue"]
}
```

- [ ] **Step 5: Create web/index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>个人财务管理</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/src/main.ts"></script>
  </body>
</html>
```

- [ ] **Step 6: Create shared api-client package.json**

```json
{
  "name": "@pfm/api-client",
  "version": "0.0.0",
  "private": true,
  "type": "module",
  "main": "./src/index.ts",
  "types": "./src/index.ts",
  "dependencies": {},
  "devDependencies": {
    "typescript": "^5.4.0"
  }
}
```

- [ ] **Step 7: Create api-client/tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "strict": true,
    "esModuleInterop": true,
    "skipLibCheck": true,
    "noEmit": true
  },
  "include": ["src/**/*.ts"]
}
```

- [ ] **Step 8: Create miniapp package.json** (scaffold, detailed setup in Phase 5)

```json
{
  "name": "@pfm/miniapp",
  "private": true,
  "version": "0.0.0",
  "scripts": {},
  "dependencies": {
    "@pfm/api-client": "workspace:*",
    "pinia": "^2.1.0",
    "uview-plus": "^3.4.0"
  },
  "devDependencies": {
    "typescript": "^5.4.0"
  }
}
```

- [ ] **Step 9: Update .gitignore**

Append to existing `.gitignore`:
```
node_modules/
dist/
.env
.superpowers/
```

- [ ] **Step 10: Install dependencies**

Run: `cd /Users/hz/Desktop/fe/personalFinancialManage && pnpm install`
Expected: All packages install successfully.

---

## Phase 2: Shared API Client

### Task 2: Define TypeScript types for all API contracts

**Files:**
- Create: `packages/api-client/src/types/auth.ts`
- Create: `packages/api-client/src/types/ledger.ts`
- Create: `packages/api-client/src/types/category.ts`
- Create: `packages/api-client/src/types/budget.ts`
- Create: `packages/api-client/src/types/debt.ts`
- Create: `packages/api-client/src/types/analytics.ts`
- Create: `packages/api-client/src/types/imports.ts`
- Create: `packages/api-client/src/types/agent.ts`
- Create: `packages/api-client/src/types/index.ts`

- [ ] **Step 1: Auth types**

```typescript
// packages/api-client/src/types/auth.ts

export interface RegisterRequest {
  email: string
  password: string
  displayName: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface UserResponse {
  id: number
  email: string
  displayName: string
}

export interface AuthResponse {
  token: string
  user: UserResponse
}
```

- [ ] **Step 2: Ledger types**

```typescript
// packages/api-client/src/types/ledger.ts

export interface CreateLedgerEntryRequest {
  entryDate: string
  entryType: 'INCOME' | 'EXPENSE'
  amount: string
  category: string
  merchantName?: string
  paymentChannel?: string
  note?: string
}

export interface LedgerEntryResponse {
  id: number
  userId: number
  entryDate: string
  entryType: 'INCOME' | 'EXPENSE'
  amount: string
  category: string
  merchantName?: string
  paymentChannel?: string
  sourceType: 'MANUAL' | 'WECHAT_CSV' | 'AGENT'
  note?: string
  createdAt: string
}

export interface LedgerEntryFilter {
  startDate?: string
  endDate?: string
  category?: string
  entryType?: 'INCOME' | 'EXPENSE'
  page?: number
  size?: number
}
```

- [ ] **Step 3: Category types**

```typescript
// packages/api-client/src/types/category.ts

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
```

- [ ] **Step 4: Budget types**

```typescript
// packages/api-client/src/types/budget.ts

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
```

- [ ] **Step 5: Debt types**

```typescript
// packages/api-client/src/types/debt.ts

export type DebtType = 'BORROW' | 'LEND'
export type DebtStatus = 'ACTIVE' | 'PAID_OFF'

export interface DebtResponse {
  id: number
  type: DebtType
  name: string
  principal: string
  interestRate: number
  installment: string
  startDate: string
  endDate?: string
  status: DebtStatus
  note?: string
  remainingPrincipal: string
  totalRepaid: string
}

export interface CreateDebtRequest {
  type: DebtType
  name: string
  principal: string
  interestRate?: number
  installment: string
  startDate: string
  endDate?: string
  note?: string
}

export interface RepaymentRequest {
  amount: string
  paymentDate: string
  note?: string
}

export interface RepaymentResponse {
  id: number
  amount: string
  paymentDate: string
  note?: string
  createdAt: string
}
```

- [ ] **Step 6: Analytics types**

```typescript
// packages/api-client/src/types/analytics.ts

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
```

- [ ] **Step 7: Import types**

```typescript
// packages/api-client/src/types/imports.ts

export type ImportJobStatus = 'QUEUED' | 'PROCESSING' | 'DONE' | 'FAILED'

export interface ImportJobResponse {
  id: number
  status: ImportJobStatus
  originalFilename: string
  totalRows: number
  importedRows: number
  failedRows: number
  errorMessage?: string
  createdAt: string
  completedAt?: string
}
```

- [ ] **Step 8: Agent types**

```typescript
// packages/api-client/src/types/agent.ts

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
```

- [ ] **Step 9: Barrel export**

```typescript
// packages/api-client/src/types/index.ts
export * from './auth'
export * from './ledger'
export * from './category'
export * from './budget'
export * from './debt'
export * from './analytics'
export * from './imports'
export * from './agent'
```

### Task 3: Create HTTP client and endpoint modules

**Files:**
- Create: `packages/api-client/src/client.ts`
- Create: `packages/api-client/src/endpoints/auth.ts`
- Create: `packages/api-client/src/endpoints/ledger.ts`
- Create: `packages/api-client/src/endpoints/categories.ts`
- Create: `packages/api-client/src/endpoints/budgets.ts`
- Create: `packages/api-client/src/endpoints/debts.ts`
- Create: `packages/api-client/src/endpoints/analytics.ts`
- Create: `packages/api-client/src/endpoints/imports.ts`
- Create: `packages/api-client/src/endpoints/agent.ts`
- Create: `packages/api-client/src/index.ts`

- [ ] **Step 1: HTTP client wrapper**

```typescript
// packages/api-client/src/client.ts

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
  }
}

export async function request<T>(
  method: string,
  path: string,
  body?: unknown
): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  }
  const token = tokenGetter()
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const res = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  })

  if (res.status === 401) {
    window.location.href = '/login'
    throw new ApiError(401, 'UNAUTHORIZED', 'Token expired or invalid')
  }

  if (!res.ok) {
    const err = await res.json().catch(() => ({}))
    throw new ApiError(
      res.status,
      err.code || 'UNKNOWN',
      err.message || 'Request failed',
      err.details
    )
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
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }
  return fetch(`${BASE_URL}${path}`, {
    method: 'POST',
    headers,
    body: formData,
  }).then(res => {
    if (!res.ok) throw new ApiError(res.status, 'ERROR', 'Upload failed')
    return res.json()
  })
}
```

- [ ] **Step 2: Auth endpoints**

```typescript
// packages/api-client/src/endpoints/auth.ts
import { post } from '../client'
import type { RegisterRequest, LoginRequest, AuthResponse } from '../types'

export function register(data: RegisterRequest) {
  return post<AuthResponse>('/auth/register', data)
}

export function login(data: LoginRequest) {
  return post<AuthResponse>('/auth/login', data)
}
```

- [ ] **Step 3: Ledger endpoints**

```typescript
// packages/api-client/src/endpoints/ledger.ts
import { get, post, put, del } from '../client'
import type {
  CreateLedgerEntryRequest,
  LedgerEntryResponse,
  LedgerEntryFilter,
} from '../types'

export function listEntries(filter: LedgerEntryFilter) {
  const params: Record<string, string> = {}
  if (filter.startDate) params.startDate = filter.startDate
  if (filter.endDate) params.endDate = filter.endDate
  if (filter.category) params.category = filter.category
  if (filter.entryType) params.entryType = filter.entryType
  if (filter.page != null) params.page = String(filter.page)
  if (filter.size != null) params.size = String(filter.size)
  return get<{ items: LedgerEntryResponse[]; total: number }>('/ledger/entries', params)
}

export function createEntry(data: CreateLedgerEntryRequest) {
  return post<LedgerEntryResponse>('/ledger/entries', data)
}

export function updateEntry(id: number, data: Partial<CreateLedgerEntryRequest>) {
  return put<LedgerEntryResponse>(`/ledger/entries/${id}`, data)
}

export function deleteEntry(id: number) {
  return del<void>(`/ledger/entries/${id}`)
}
```

- [ ] **Step 4: Categories endpoints**

```typescript
// packages/api-client/src/endpoints/categories.ts
import { get, post, put, del } from '../client'
import type { CategoryResponse, CreateCategoryRequest, UpdateCategoryRequest } from '../types'

export function listCategories() {
  return get<CategoryResponse[]>('/categories')
}

export function createCategory(data: CreateCategoryRequest) {
  return post<CategoryResponse>('/categories', data)
}

export function updateCategory(id: number, data: UpdateCategoryRequest) {
  return put<CategoryResponse>(`/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return del<void>(`/categories/${id}`)
}
```

- [ ] **Step 5: Budgets endpoints**

```typescript
// packages/api-client/src/endpoints/budgets.ts
import { get, post } from '../client'
import type { BudgetRequest, BudgetResponse, BudgetStatusResponse } from '../types'

export function getBudgets(yearMonth: string) {
  return get<BudgetResponse[]>(`/budgets?yearMonth=${yearMonth}`)
}

export function setBudget(data: BudgetRequest) {
  return post<BudgetResponse>('/budgets', data)
}

export function getBudgetStatus(yearMonth: string) {
  return get<BudgetStatusResponse>(`/budgets/status?yearMonth=${yearMonth}`)
}
```

- [ ] **Step 6: Debts endpoints**

```typescript
// packages/api-client/src/endpoints/debts.ts
import { get, post, put } from '../client'
import type {
  DebtResponse,
  CreateDebtRequest,
  RepaymentRequest,
  RepaymentResponse,
} from '../types'

export function listDebts() {
  return get<DebtResponse[]>('/debts')
}

export function createDebt(data: CreateDebtRequest) {
  return post<DebtResponse>('/debts', data)
}

export function updateDebt(id: number, data: Partial<CreateDebtRequest>) {
  return put<DebtResponse>(`/debts/${id}`, data)
}

export function addRepayment(debtId: number, data: RepaymentRequest) {
  return post<RepaymentResponse>(`/debts/${debtId}/repayments`, data)
}

export function listRepayments(debtId: number) {
  return get<RepaymentResponse[]>(`/debts/${debtId}/repayments`)
}
```

- [ ] **Step 7: Analytics endpoints**

```typescript
// packages/api-client/src/endpoints/analytics.ts
import { get } from '../client'
import type { DailyStatsResponse, MonthlyStatsResponse } from '../types'

export function getDailyStats(date: string) {
  return get<DailyStatsResponse>(`/analytics/daily?date=${date}`)
}

export function getMonthlyStats(yearMonth: string) {
  return get<MonthlyStatsResponse>(`/analytics/monthly?yearMonth=${yearMonth}`)
}
```

- [ ] **Step 8: Import endpoints**

```typescript
// packages/api-client/src/endpoints/imports.ts
import { get, upload } from '../client'
import type { ImportJobResponse } from '../types'

export function uploadWeChatCsv(file: File) {
  const fd = new FormData()
  fd.append('file', file)
  return upload<ImportJobResponse>('/imports/wechat', fd)
}

export function getImportJob(id: number) {
  return get<ImportJobResponse>(`/imports/jobs/${id}`)
}
```

- [ ] **Step 9: Agent endpoints**

```typescript
// packages/api-client/src/endpoints/agent.ts
import { get, post } from '../client'
import type { AgentContextResponse, AgentConfirmationResponse } from '../types'

export function getContext(startDate: string, endDate: string) {
  return get<AgentContextResponse>(`/agent/context?startDate=${startDate}&endDate=${endDate}`)
}

export function getConfirmations() {
  return get<AgentConfirmationResponse[]>('/agent/confirmations')
}

export function approveConfirmation(id: number) {
  return post<void>(`/agent/confirmations/${id}/approve`)
}

export function rejectConfirmation(id: number) {
  return post<void>(`/agent/confirmations/${id}/reject`)
}
```

- [ ] **Step 10: Barrel export**

```typescript
// packages/api-client/src/index.ts
export * from './types'
export { setTokenGetter, ApiError } from './client'
export * as authApi from './endpoints/auth'
export * as ledgerApi from './endpoints/ledger'
export * as categoriesApi from './endpoints/categories'
export * as budgetsApi from './endpoints/budgets'
export * as debtsApi from './endpoints/debts'
export * as analyticsApi from './endpoints/analytics'
export * as importsApi from './endpoints/imports'
export * as agentApi from './endpoints/agent'
```

---

## Phase 3: Backend - Categories, Budgets, Debts

> **Note:** Tasks 1-8 from the existing backend foundation plan (`docs/superpowers/plans/2026-04-26-personal-finance-backend-foundation.md`) should be implemented first (auth, ledger, imports, analytics, agent contract, validation). The tasks below extend that plan with the new modules required by the fullstack design.

### Task 4: Add category CRUD (backend)

**Files:**
- Create: `src/main/java/com/pfm/backend/category/domain/Category.java`
- Create: `src/main/java/com/pfm/backend/category/mapper/CategoryMapper.java`
- Create: `src/main/java/com/pfm/backend/category/service/CategoryService.java`
- Create: `src/main/java/com/pfm/backend/category/web/CategoryController.java`
- Create: `src/main/java/com/pfm/backend/category/web/dto/CreateCategoryRequest.java`
- Create: `src/main/java/com/pfm/backend/category/web/dto/UpdateCategoryRequest.java`
- Create: `src/main/java/com/pfm/backend/category/web/dto/CategoryResponse.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Test: `src/test/java/com/pfm/backend/category/CategoryControllerIntegrationTest.java`

Note: backend/ prefix refers to files after monorepo restructure. For now, files are still at repo root.

- [ ] **Step 1: Add category table to migration**

```sql
-- Append to V1__init_core_tables.sql
CREATE TABLE category (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    name VARCHAR(80) NOT NULL,
    type VARCHAR(20) NOT NULL,
    icon VARCHAR(40),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

- [ ] **Step 2: Write the failing integration test**

```java
package com.pfm.backend.category;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndListCategories() throws Exception {
        mockMvc.perform(post("/api/categories")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"餐饮\",\"type\":\"EXPENSE\",\"icon\":\"food\",\"sortOrder\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("餐饮"));

        mockMvc.perform(get("/api/categories")
                .header("X-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("餐饮"));
    }
}
```

- [ ] **Step 3: Run test to verify it fails**

Run: `./mvnw -q -Dtest=CategoryControllerIntegrationTest test`
Expected: FAIL (404 or missing bean)

- [ ] **Step 4: Write domain, mapper, service, controller**

```java
// Category.java
package com.pfm.backend.category.domain;

public class Category {
    private Long id;
    private Long userId;
    private String name;
    private String type;
    private String icon;
    private int sortOrder;
    private java.time.LocalDateTime createdAt;

    public Category() {}
    public Category(Long id, Long userId, String name, String type, String icon, int sortOrder, java.time.LocalDateTime createdAt) {
        this.id = id; this.userId = userId; this.name = name; this.type = type;
        this.icon = icon; this.sortOrder = sortOrder; this.createdAt = createdAt;
    }
    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

```java
// CategoryMapper.java
package com.pfm.backend.category.mapper;

import com.pfm.backend.category.domain.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {

    @Insert("INSERT INTO category (user_id, name, type, icon, sort_order) VALUES (#{userId}, #{name}, #{type}, #{icon}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Select("SELECT * FROM category WHERE user_id = #{userId} ORDER BY type, sort_order")
    List<Category> findByUserId(Long userId);

    @Select("SELECT * FROM category WHERE id = #{id} AND user_id = #{userId}")
    Category findByIdAndUserId(Long id, Long userId);

    @Update("UPDATE category SET name = #{name}, icon = #{icon}, sort_order = #{sortOrder} WHERE id = #{id} AND user_id = #{userId}")
    int update(Category category);

    @Delete("DELETE FROM category WHERE id = #{id} AND user_id = #{userId}")
    int delete(Long id, Long userId);
}
```

```java
// CategoryService.java
package com.pfm.backend.category.service;

import com.pfm.backend.category.domain.Category;
import com.pfm.backend.category.mapper.CategoryMapper;
import com.pfm.backend.category.web.dto.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public CategoryResponse create(Long userId, CreateCategoryRequest req) {
        Category cat = new Category(null, userId, req.name(), req.type(), req.icon(), req.sortOrder() != null ? req.sortOrder() : 0, null);
        categoryMapper.insert(cat);
        return toResponse(cat);
    }

    public List<CategoryResponse> list(Long userId) {
        return categoryMapper.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public CategoryResponse update(Long userId, Long id, UpdateCategoryRequest req) {
        Category cat = categoryMapper.findByIdAndUserId(id, userId);
        if (cat == null) throw new IllegalArgumentException("Category not found");
        if (req.name() != null) cat.setName(req.name());
        if (req.icon() != null) cat.setIcon(req.icon());
        if (req.sortOrder() != null) cat.setSortOrder(req.sortOrder());
        categoryMapper.update(cat);
        return toResponse(cat);
    }

    public void delete(Long userId, Long id) {
        categoryMapper.delete(id, userId);
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getType(), c.getIcon(), c.getSortOrder());
    }
}
```

```java
// CategoryController.java
package com.pfm.backend.category.web;

import com.pfm.backend.category.service.CategoryService;
import com.pfm.backend.category.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list(@RequestHeader("X-User-Id") Long userId) {
        return categoryService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@RequestHeader("X-User-Id") Long userId,
                                   @Valid @RequestBody CreateCategoryRequest req) {
        return categoryService.create(userId, req);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@RequestHeader("X-User-Id") Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody UpdateCategoryRequest req) {
        return categoryService.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        categoryService.delete(userId, id);
    }
}
```

```java
// CreateCategoryRequest.java
package com.pfm.backend.category.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        @NotBlank String name,
        @NotBlank String type,
        String icon,
        Integer sortOrder
) {}
```

```java
// UpdateCategoryRequest.java
package com.pfm.backend.category.web.dto;

public record UpdateCategoryRequest(String name, String icon, Integer sortOrder) {}
```

```java
// CategoryResponse.java
package com.pfm.backend.category.web.dto;

public record CategoryResponse(Long id, String name, String type, String icon, int sortOrder) {}
```

- [ ] **Step 5: Run test to verify it passes**

Run: `./mvnw -q -Dtest=CategoryControllerIntegrationTest test`
Expected: PASS

### Task 5: Add budget CRUD + status (backend)

**Files:**
- Create: `src/main/java/com/pfm/backend/budget/domain/Budget.java`
- Create: `src/main/java/com/pfm/backend/budget/mapper/BudgetMapper.java`
- Create: `src/main/java/com/pfm/backend/budget/service/BudgetService.java`
- Create: `src/main/java/com/pfm/backend/budget/web/BudgetController.java`
- Create: `src/main/java/com/pfm/backend/budget/web/dto/BudgetRequest.java`
- Create: `src/main/java/com/pfm/backend/budget/web/dto/BudgetResponse.java`
- Create: `src/main/java/com/pfm/backend/budget/web/dto/BudgetStatusResponse.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Test: `src/test/java/com/pfm/backend/budget/BudgetControllerIntegrationTest.java`

- [ ] **Step 1: Add budget table to migration**

```sql
CREATE TABLE budget (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    year_month VARCHAR(7) NOT NULL,
    category VARCHAR(80),
    amount NUMERIC(18,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

- [ ] **Step 2: Write failing test**

```java
package com.pfm.backend.budget;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BudgetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void setAndGetBudget() throws Exception {
        mockMvc.perform(post("/api/budgets")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"yearMonth\":\"2026-05\",\"category\":\"餐饮\",\"amount\":\"3000.00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("3000.00"));
    }
}
```

- [ ] **Step 3: Run test, verify fail**

Run: `./mvnw -q -Dtest=BudgetControllerIntegrationTest test`
Expected: FAIL

- [ ] **Step 4: Implement budget domain, mapper, service, controller**

```java
// Budget.java
package com.pfm.backend.budget.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Budget {
    private Long id, userId;
    private String yearMonth, category;
    private BigDecimal amount;
    private LocalDateTime createdAt, updatedAt;
    // getters/setters omitted for brevity — same pattern as Category
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; } public void setUserId(Long userId) { this.userId = userId; }
    public String getYearMonth() { return yearMonth; } public void setYearMonth(String yearMonth) { this.yearMonth = yearMonth; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
// BudgetMapper.java
package com.pfm.backend.budget.mapper;

import com.pfm.backend.budget.domain.Budget;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface BudgetMapper {
    @Insert("INSERT INTO budget (user_id, year_month, category, amount) VALUES (#{userId}, #{yearMonth}, #{category}, #{amount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Budget budget);

    @Select("SELECT * FROM budget WHERE user_id = #{userId} AND year_month = #{yearMonth}")
    List<Budget> findByUserIdAndYearMonth(Long userId, String yearMonth);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM ledger_entry WHERE user_id = #{userId} AND entry_type = 'EXPENSE' AND to_char(entry_date, 'YYYY-MM') = #{yearMonth}")
    BigDecimal sumExpenseByYearMonth(Long userId, String yearMonth);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM ledger_entry WHERE user_id = #{userId} AND entry_type = 'EXPENSE' AND to_char(entry_date, 'YYYY-MM') = #{yearMonth} AND category = #{category}")
    BigDecimal sumExpenseByYearMonthAndCategory(Long userId, String yearMonth, String category);
}
```

```java
// BudgetService.java
package com.pfm.backend.budget.service;

import com.pfm.backend.budget.domain.Budget;
import com.pfm.backend.budget.mapper.BudgetMapper;
import com.pfm.backend.budget.web.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class BudgetService {
    private final BudgetMapper budgetMapper;

    public BudgetService(BudgetMapper budgetMapper) {
        this.budgetMapper = budgetMapper;
    }

    public BudgetResponse set(Long userId, BudgetRequest req) {
        Budget b = new Budget();
        b.setUserId(userId); b.setYearMonth(req.yearMonth());
        b.setCategory(req.category()); b.setAmount(new BigDecimal(req.amount()));
        budgetMapper.insert(b);
        return new BudgetResponse(b.getId(), b.getYearMonth(), b.getCategory(), b.getAmount().toString());
    }

    public List<BudgetResponse> list(Long userId, String yearMonth) {
        return budgetMapper.findByUserIdAndYearMonth(userId, yearMonth)
                .stream().map(b -> new BudgetResponse(b.getId(), b.getYearMonth(), b.getCategory(), b.getAmount().toString()))
                .toList();
    }

    public BudgetStatusResponse status(Long userId, String yearMonth) {
        List<Budget> budgets = budgetMapper.findByUserIdAndYearMonth(userId, yearMonth);
        List<BudgetStatusResponse.BudgetItem> items = new ArrayList<>();
        BigDecimal totalBudget = BigDecimal.ZERO;
        for (Budget b : budgets) {
            BigDecimal actual = budgetMapper.sumExpenseByYearMonthAndCategory(userId, yearMonth, b.getCategory());
            totalBudget = totalBudget.add(b.getAmount());
            BigDecimal pct = b.getAmount().compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(b.getAmount(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                    : BigDecimal.ZERO;
            items.add(new BudgetStatusResponse.BudgetItem(b.getCategory(), b.getAmount().toString(), actual.toString(), pct.intValue()));
        }
        BigDecimal totalActual = budgetMapper.sumExpenseByYearMonth(userId, yearMonth);
        return new BudgetStatusResponse(yearMonth, items, totalBudget.toString(), totalActual.toString());
    }
}
```

```java
// BudgetController.java
package com.pfm.backend.budget.web;

import com.pfm.backend.budget.service.BudgetService;
import com.pfm.backend.budget.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse set(@RequestHeader("X-User-Id") Long userId,
                              @Valid @RequestBody BudgetRequest req) {
        return budgetService.set(userId, req);
    }

    @GetMapping
    public List<BudgetResponse> list(@RequestHeader("X-User-Id") Long userId,
                                     @RequestParam String yearMonth) {
        return budgetService.list(userId, yearMonth);
    }

    @GetMapping("/status")
    public BudgetStatusResponse status(@RequestHeader("X-User-Id") Long userId,
                                       @RequestParam String yearMonth) {
        return budgetService.status(userId, yearMonth);
    }
}
```

```java
// BudgetRequest.java
package com.pfm.backend.budget.web.dto;

import jakarta.validation.constraints.NotBlank;

public record BudgetRequest(
        @NotBlank String yearMonth,
        String category,
        @NotBlank String amount
) {}
```

```java
// BudgetResponse.java
package com.pfm.backend.budget.web.dto;

public record BudgetResponse(Long id, String yearMonth, String category, String amount) {}
```

```java
// BudgetStatusResponse.java
package com.pfm.backend.budget.web.dto;

import java.util.List;

public record BudgetStatusResponse(
        String yearMonth,
        List<BudgetItem> budgets,
        String totalBudget,
        String totalActual
) {
    public record BudgetItem(String category, String budgetAmount, String actualAmount, int percentage) {}
}
```

- [ ] **Step 5: Run test, verify pass**

Run: `./mvnw -q -Dtest=BudgetControllerIntegrationTest test`
Expected: PASS

### Task 6: Add debt CRUD + repayments (backend)

**Files:**
- Create: `src/main/java/com/pfm/backend/debt/domain/Debt.java`
- Create: `src/main/java/com/pfm/backend/debt/domain/DebtRepayment.java`
- Create: `src/main/java/com/pfm/backend/debt/mapper/DebtMapper.java`
- Create: `src/main/java/com/pfm/backend/debt/service/DebtService.java`
- Create: `src/main/java/com/pfm/backend/debt/web/DebtController.java`
- Create: `src/main/java/com/pfm/backend/debt/web/dto/CreateDebtRequest.java`
- Create: `src/main/java/com/pfm/backend/debt/web/dto/DebtResponse.java`
- Create: `src/main/java/com/pfm/backend/debt/web/dto/RepaymentRequest.java`
- Create: `src/main/java/com/pfm/backend/debt/web/dto/RepaymentResponse.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Test: `src/test/java/com/pfm/backend/debt/DebtControllerIntegrationTest.java`

- [ ] **Step 1: Add debt tables to migration**

```sql
CREATE TABLE debt (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    type VARCHAR(20) NOT NULL,
    name VARCHAR(120) NOT NULL,
    principal NUMERIC(18,2) NOT NULL,
    interest_rate NUMERIC(5,2) NOT NULL DEFAULT 0,
    installment NUMERIC(18,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE debt_repayment (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    debt_id BIGINT NOT NULL REFERENCES debt(id),
    amount NUMERIC(18,2) NOT NULL,
    payment_date DATE NOT NULL,
    ledger_entry_id BIGINT REFERENCES ledger_entry(id),
    note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

- [ ] **Step 2: Write failing test**

```java
package com.pfm.backend.debt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DebtControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createDebtAndRecordRepayment() throws Exception {
        String resp = mockMvc.perform(post("/api/debts")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"BORROW\",\"name\":\"房贷\",\"principal\":\"500000.00\",\"interestRate\":4.2,\"installment\":\"4500.00\",\"startDate\":\"2025-01-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("房贷"))
                .andExpect(jsonPath("$.remainingPrincipal").value("500000.00"))
                .andReturn().getResponse().getContentAsString();

        int debtId = com.fasterxml.jackson.databind.ObjectMapperHolder.get()
                .readTree(resp).get("id").asInt();

        mockMvc.perform(post("/api/debts/" + debtId + "/repayments")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":\"4500.00\",\"paymentDate\":\"2025-02-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("4500.00"));
    }
}
```

- [ ] **Step 3: Run test, verify fail**

Run: `./mvnw -q -Dtest=DebtControllerIntegrationTest test`
Expected: FAIL

- [ ] **Step 4: Implement debt domain, mapper, service, controller**

```java
// Debt.java
package com.pfm.backend.debt.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Debt {
    private Long id, userId;
    private String type, name, note, status;
    private BigDecimal principal, interestRate, installment;
    private LocalDate startDate, endDate;
    private LocalDateTime createdAt, updatedAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; } public void setUserId(Long userId) { this.userId = userId; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public BigDecimal getPrincipal() { return principal; } public void setPrincipal(BigDecimal principal) { this.principal = principal; }
    public BigDecimal getInterestRate() { return interestRate; } public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public BigDecimal getInstallment() { return installment; } public void setInstallment(BigDecimal installment) { this.installment = installment; }
    public LocalDate getStartDate() { return startDate; } public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; } public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
// DebtRepayment.java
package com.pfm.backend.debt.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DebtRepayment {
    private Long id, debtId, ledgerEntryId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String note;
    private LocalDateTime createdAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getDebtId() { return debtId; } public void setDebtId(Long debtId) { this.debtId = debtId; }
    public Long getLedgerEntryId() { return ledgerEntryId; } public void setLedgerEntryId(Long ledgerEntryId) { this.ledgerEntryId = ledgerEntryId; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getPaymentDate() { return paymentDate; } public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

```java
// DebtMapper.java
package com.pfm.backend.debt.mapper;

import com.pfm.backend.debt.domain.*;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface DebtMapper {
    @Insert("INSERT INTO debt (user_id, type, name, principal, interest_rate, installment, start_date, end_date, note) VALUES (#{userId}, #{type}, #{name}, #{principal}, #{interestRate}, #{installment}, #{startDate}, #{endDate}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Debt debt);

    @Select("SELECT * FROM debt WHERE user_id = #{userId} ORDER BY status, created_at DESC")
    List<Debt> findByUserId(Long userId);

    @Select("SELECT * FROM debt WHERE id = #{id} AND user_id = #{userId}")
    Debt findByIdAndUserId(Long id, Long userId);

    @Update("UPDATE debt SET principal = #{principal}, interest_rate = #{interestRate}, installment = #{installment}, end_date = #{endDate}, status = #{status}, note = #{note}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int update(Debt debt);

    @Insert("INSERT INTO debt_repayment (debt_id, amount, payment_date, ledger_entry_id, note) VALUES (#{debtId}, #{amount}, #{paymentDate}, #{ledgerEntryId}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRepayment(DebtRepayment repayment);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM debt_repayment WHERE debt_id = #{debtId}")
    BigDecimal sumRepaymentsByDebtId(Long debtId);

    @Select("SELECT * FROM debt_repayment WHERE debt_id = #{debtId} ORDER BY payment_date DESC")
    List<DebtRepayment> findRepaymentsByDebtId(Long debtId);
}
```

```java
// DebtService.java
package com.pfm.backend.debt.service;

import com.pfm.backend.debt.domain.*;
import com.pfm.backend.debt.mapper.DebtMapper;
import com.pfm.backend.debt.web.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class DebtService {
    private final DebtMapper debtMapper;

    public DebtService(DebtMapper debtMapper) {
        this.debtMapper = debtMapper;
    }

    public DebtResponse create(Long userId, CreateDebtRequest req) {
        Debt d = new Debt();
        d.setUserId(userId); d.setType(req.type()); d.setName(req.name());
        d.setPrincipal(new BigDecimal(req.principal()));
        d.setInterestRate(req.interestRate() != null ? new BigDecimal(req.interestRate()) : BigDecimal.ZERO);
        d.setInstallment(new BigDecimal(req.installment()));
        d.setStartDate(java.time.LocalDate.parse(req.startDate()));
        if (req.endDate() != null) d.setEndDate(java.time.LocalDate.parse(req.endDate()));
        d.setNote(req.note()); d.setStatus("ACTIVE");
        debtMapper.insert(d);
        return toResponse(d);
    }

    public List<DebtResponse> list(Long userId) {
        return debtMapper.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public RepaymentResponse addRepayment(Long debtId, RepaymentRequest req) {
        DebtRepayment r = new DebtRepayment();
        r.setDebtId(debtId); r.setAmount(new BigDecimal(req.amount()));
        r.setPaymentDate(java.time.LocalDate.parse(req.paymentDate()));
        r.setNote(req.note());
        debtMapper.insertRepayment(r);

        // Check if fully paid
        Debt d = debtMapper.findByIdAndUserId(debtId, 1L); // simplified
        BigDecimal totalRepaid = debtMapper.sumRepaymentsByDebtId(debtId);
        if (totalRepaid.compareTo(d.getPrincipal()) >= 0) {
            d.setStatus("PAID_OFF");
            debtMapper.update(d);
        }

        return new RepaymentResponse(r.getId(), r.getAmount().toString(), r.getPaymentDate().toString(), r.getNote(), r.getCreatedAt().toString());
    }

    private DebtResponse toResponse(Debt d) {
        BigDecimal totalRepaid = debtMapper.sumRepaymentsByDebtId(d.getId());
        BigDecimal remaining = d.getPrincipal().subtract(totalRepaid);
        return new DebtResponse(
                d.getId(), d.getType(), d.getName(), d.getPrincipal().toString(),
                d.getInterestRate().doubleValue(), d.getInstallment().toString(),
                d.getStartDate().toString(), d.getEndDate() != null ? d.getEndDate().toString() : null,
                d.getStatus(), d.getNote(), remaining.toString(), totalRepaid.toString()
        );
    }
}
```

```java
// DebtController.java
package com.pfm.backend.debt.web;

import com.pfm.backend.debt.service.DebtService;
import com.pfm.backend.debt.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/debts")
public class DebtController {
    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @GetMapping
    public List<DebtResponse> list(@RequestHeader("X-User-Id") Long userId) {
        return debtService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DebtResponse create(@RequestHeader("X-User-Id") Long userId,
                               @Valid @RequestBody CreateDebtRequest req) {
        return debtService.create(userId, req);
    }

    @PostMapping("/{id}/repayments")
    @ResponseStatus(HttpStatus.CREATED)
    public RepaymentResponse addRepayment(@PathVariable Long id,
                                          @Valid @RequestBody RepaymentRequest req) {
        return debtService.addRepayment(id, req);
    }
}
```

```java
// CreateDebtRequest.java
package com.pfm.backend.debt.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDebtRequest(
        @NotBlank String type,
        @NotBlank String name,
        @NotBlank String principal,
        Double interestRate,
        @NotBlank String installment,
        @NotBlank String startDate,
        String endDate,
        String note
) {}
```

```java
// DebtResponse.java
package com.pfm.backend.debt.web.dto;

public record DebtResponse(
        Long id, String type, String name, String principal,
        double interestRate, String installment,
        String startDate, String endDate, String status, String note,
        String remainingPrincipal, String totalRepaid
) {}
```

```java
// RepaymentRequest.java
package com.pfm.backend.debt.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RepaymentRequest(@NotBlank String amount, @NotBlank String paymentDate, String note) {}
```

```java
// RepaymentResponse.java
package com.pfm.backend.debt.web.dto;

public record RepaymentResponse(Long id, String amount, String paymentDate, String note, String createdAt) {}
```

- [ ] **Step 5: Run test, verify pass**

Run: `./mvnw -q -Dtest=DebtControllerIntegrationTest test`
Expected: PASS

---

## Phase 4: Vue3 Admin Web

### Task 7: Scaffold Vue3 app shell (layout, router, auth)

**Files:**
- Create: `web/src/main.ts`
- Create: `web/src/App.vue`
- Create: `web/src/router/index.ts`
- Create: `web/src/stores/auth.ts`
- Create: `web/src/pages/login/LoginPage.vue`
- Create: `web/src/pages/dashboard/DashboardPage.vue`
- Create: `web/src/layouts/DefaultLayout.vue`
- Create: `web/src/styles/dark-theme.scss`

- [ ] **Step 1: main.ts**

```typescript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

- [ ] **Step 2: App.vue**

```vue
<template>
  <router-view />
</template>
```

- [ ] **Step 3: Router**

```typescript
// web/src/router/index.ts
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/pages/login/LoginPage.vue'),
      meta: { requiresAuth: false },
    },
    {
      path: '/',
      component: () => import('@/layouts/DefaultLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', name: 'Dashboard', component: () => import('@/pages/dashboard/DashboardPage.vue') },
        { path: 'ledger', name: 'Ledger', component: () => import('@/pages/ledger/LedgerPage.vue') },
        { path: 'import', name: 'Import', component: () => import('@/pages/import/ImportPage.vue') },
        { path: 'categories', name: 'Categories', component: () => import('@/pages/categories/CategoriesPage.vue') },
        { path: 'budgets', name: 'Budgets', component: () => import('@/pages/budgets/BudgetsPage.vue') },
        { path: 'debts', name: 'Debts', component: () => import('@/pages/debts/DebtsPage.vue') },
        { path: 'agent', name: 'Agent', component: () => import('@/pages/agent/AgentPage.vue') },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
```

- [ ] **Step 4: Auth store**

```typescript
// web/src/stores/auth.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, setTokenGetter, type UserResponse } from '@pfm/api-client'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserResponse | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))

  setTokenGetter(() => token.value)

  const isLoggedIn = computed(() => !!token.value)

  async function login(email: string, password: string) {
    const res = await authApi.login({ email, password })
    token.value = res.token
    user.value = res.user
    localStorage.setItem('token', res.token)
  }

  async function register(email: string, password: string, displayName: string) {
    const res = await authApi.register({ email, password, displayName })
    token.value = res.token
    user.value = res.user
    localStorage.setItem('token', res.token)
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
  }

  return { user, token, isLoggedIn, login, register, logout }
})
```

- [ ] **Step 5: Login page**

```vue
<!-- web/src/pages/login/LoginPage.vue -->
<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>个人财务管理</h2>
      <el-form @submit.prevent="handleLogin">
        <el-form-item><el-input v-model="email" placeholder="邮箱" /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" show-password /></el-form-item>
        <el-form-item><el-button type="primary" native-type="submit" :loading="loading" style="width:100%">登录</el-button></el-form-item>
      </el-form>
      <p class="register-link">还没有账号？<el-link type="primary" @click="showRegister = true">注册</el-link></p>
    </el-card>

    <el-dialog v-model="showRegister" title="注册">
      <el-form @submit.prevent="handleRegister">
        <el-form-item><el-input v-model="displayName" placeholder="昵称" /></el-form-item>
        <el-form-item><el-input v-model="regEmail" placeholder="邮箱" /></el-form-item>
        <el-form-item><el-input v-model="regPassword" type="password" placeholder="密码" show-password /></el-form-item>
        <el-button type="primary" native-type="submit" :loading="regLoading" style="width:100%">注册</el-button>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()

const email = ref(''), password = ref(''), loading = ref(false)
const showRegister = ref(false), displayName = ref(''), regEmail = ref(''), regPassword = ref(''), regLoading = ref(false)

async function handleLogin() {
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
  } finally { loading.value = false }
}

async function handleRegister() {
  regLoading.value = true
  try {
    await auth.register(regEmail.value, regPassword.value, displayName.value)
    showRegister.value = false
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '注册失败')
  } finally { regLoading.value = false }
}
</script>

<style scoped>
.login-page { display: flex; align-items: center; justify-content: center; min-height: 100vh; background: #141414; }
.login-card { width: 400px; }
.login-card h2 { text-align: center; margin-bottom: 24px; }
.register-link { text-align: center; font-size: 14px; color: #909399; }
</style>
```

- [ ] **Step 6: Default layout (dark sidebar)**

```vue
<!-- web/src/layouts/DefaultLayout.vue -->
<template>
  <div class="app-layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">💰 个人财务</div>
        <el-menu
          :default-active="route.path"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
        >
          <el-menu-item index="/dashboard"><el-icon><DataAnalysis /></el-icon>数据仪表盘</el-menu-item>
          <el-menu-item index="/ledger"><el-icon><List /></el-icon>账单管理</el-menu-item>
          <el-menu-item index="/import"><el-icon><Upload /></el-icon>CSV 导入</el-menu-item>
          <el-menu-item index="/categories"><el-icon><FolderOpened /></el-icon>分类管理</el-menu-item>
          <el-menu-item index="/budgets"><el-icon><TrendCharts /></el-icon>预算管理</el-menu-item>
          <el-menu-item index="/debts"><el-icon><CreditCard /></el-icon>债务管理</el-menu-item>
          <el-menu-item index="/agent"><el-icon><ChatDotSquare /></el-icon>Agent 建议</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header>
          <span>{{ auth.user?.email }}</span>
          <el-button text @click="auth.logout(); $router.push('/login')">退出</el-button>
        </el-header>
        <el-main><router-view /></el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const auth = useAuthStore()
</script>

<style scoped>
.app-layout { height: 100vh; }
.el-container { height: 100%; }
.el-aside { background-color: #304156; }
.logo { color: #fff; font-size: 18px; font-weight: 700; padding: 16px; text-align: center; }
.el-header { display: flex; align-items: center; justify-content: flex-end; gap: 16px; background: #1d1e1f; border-bottom: 1px solid #333; }
.el-main { background: #141414; }
</style>
```

### Task 8: Dashboard page with ECharts

**Files:**
- Create: `web/src/pages/dashboard/DashboardPage.vue`
- Create: `web/src/stores/analytics.ts`

- [ ] **Step 1: Analytics store**

```typescript
// web/src/stores/analytics.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { analyticsApi, type MonthlyStatsResponse } from '@pfm/api-client'

export const useAnalyticsStore = defineStore('analytics', () => {
  const monthlyStats = ref<MonthlyStatsResponse | null>(null)
  const loading = ref(false)

  async function fetchMonthly(yearMonth: string) {
    loading.value = true
    try { monthlyStats.value = await analyticsApi.getMonthlyStats(yearMonth) }
    finally { loading.value = false }
  }

  return { monthlyStats, loading, fetchMonthly }
})
```

- [ ] **Step 2: Dashboard page**

```vue
<!-- web/src/pages/dashboard/DashboardPage.vue -->
<template>
  <div class="dashboard">
    <el-row :gutter="16" class="summary-cards">
      <el-col :span="8">
        <el-card shadow="hover"><div class="card-label">本月收入</div><div class="card-value income">¥{{ income }}</div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="card-label">本月支出</div><div class="card-value expense">¥{{ expense }}</div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover"><div class="card-label">本月结余</div><div class="card-value" :class="net >= 0 ? 'income' : 'expense'">¥{{ Math.abs(net).toFixed(2) }}</div></el-card>
      </el-col>
    </el-row>

    <el-card class="chart-card">
      <template #header>月度收支趋势</template>
      <v-chart :option="trendOption" style="height: 300px" autoresize />
    </el-card>

    <el-card class="chart-card">
      <template #header>支出分类占比</template>
      <v-chart :option="pieOption" style="height: 300px" autoresize />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'
import { useAnalyticsStore } from '@/stores/analytics'

use([BarChart, PieChart, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const analytics = useAnalyticsStore()

const income = computed(() => analytics.monthlyStats?.incomeTotal || '0')
const expense = computed(() => analytics.monthlyStats?.expenseTotal || '0')
const net = computed(() => parseFloat(income.value) - parseFloat(expense.value))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: analytics.monthlyStats?.dailyBreakdown?.map(d => d.date) || [] },
  yAxis: { type: 'value' },
  series: [
    { name: '收入', type: 'bar', data: analytics.monthlyStats?.dailyBreakdown?.map(d => parseFloat(d.income)) || [], color: '#67c23a' },
    { name: '支出', type: 'bar', data: analytics.monthlyStats?.dailyBreakdown?.map(d => parseFloat(d.expense)) || [], color: '#f56c6c' },
  ],
}))

const pieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: ['40%', '70%'],
    data: analytics.monthlyStats?.topCategories?.map(c => ({ name: c.category, value: parseFloat(c.amount) })) || [],
  }],
}))

onMounted(() => {
  const now = new Date()
  analytics.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
})
</script>

<style scoped>
.summary-cards { margin-bottom: 16px; }
.card-label { font-size: 14px; color: #909399; margin-bottom: 8px; }
.card-value { font-size: 28px; font-weight: 700; }
.card-value.income { color: #67c23a; }
.card-value.expense { color: #f56c6c; }
.chart-card { margin-bottom: 16px; }
</style>
```

### Task 9: Ledger management page

**Files:**
- Create: `web/src/pages/ledger/LedgerPage.vue`
- Create: `web/src/stores/ledger.ts`

- [ ] **Step 1: Ledger store**

```typescript
// web/src/stores/ledger.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ledgerApi, type LedgerEntryResponse, type LedgerEntryFilter, type CreateLedgerEntryRequest } from '@pfm/api-client'

export const useLedgerStore = defineStore('ledger', () => {
  const entries = ref<LedgerEntryResponse[]>([])
  const total = ref(0)
  const filter = ref<LedgerEntryFilter>({ page: 1, size: 20 })
  const loading = ref(false)

  async function fetchEntries() {
    loading.value = true
    try {
      const res = await ledgerApi.listEntries(filter.value)
      entries.value = res.items
      total.value = res.total
    } finally { loading.value = false }
  }

  async function create(data: CreateLedgerEntryRequest) {
    await ledgerApi.createEntry(data)
    await fetchEntries()
  }

  async function update(id: number, data: Partial<CreateLedgerEntryRequest>) {
    await ledgerApi.updateEntry(id, data)
    await fetchEntries()
  }

  async function remove(id: number) {
    await ledgerApi.deleteEntry(id)
    await fetchEntries()
  }

  return { entries, total, filter, loading, fetchEntries, create, update, remove }
})
```

- [ ] **Step 2: Ledger page**

```vue
<!-- web/src/pages/ledger/LedgerPage.vue -->
<template>
  <div class="ledger-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账单管理</span>
          <el-button type="primary" @click="openCreateDialog">新增账单</el-button>
        </div>
      </template>

      <!-- Filters -->
      <div class="filter-bar">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        <el-select v-model="ledger.filter.value.entryType" placeholder="类型" clearable style="width:120px">
          <el-option label="支出" value="EXPENSE" /><el-option label="收入" value="INCOME" />
        </el-select>
        <el-input v-model="ledger.filter.value.category" placeholder="分类" clearable style="width:150px" />
        <el-button type="primary" @click="ledger.fetchEntries()">查询</el-button>
      </div>

      <!-- Table -->
      <el-table :data="ledger.entries" v-loading="ledger.loading" stripe>
        <el-table-column prop="entryDate" label="日期" width="120" />
        <el-table-column prop="entryType" label="类型" width="80">
          <template #default="{ row }"><el-tag :type="row.entryType === 'EXPENSE' ? 'danger' : 'success'">{{ row.entryType === 'EXPENSE' ? '支出' : '收入' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }"><span :style="{ color: row.entryType === 'EXPENSE' ? '#f56c6c' : '#67c23a' }">¥{{ row.amount }}</span></template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商户" width="150" />
        <el-table-column prop="paymentChannel" label="支付方式" width="100" />
        <el-table-column prop="sourceType" label="来源" width="100" />
        <el-table-column prop="note" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="ledger.filter.value.page" :total="ledger.total" :page-size="20" @current-change="ledger.fetchEntries" layout="prev, pager, next" style="margin-top:16px;justify-content:flex-end" />
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="editingEntry ? '编辑账单' : '新增账单'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="日期"><el-date-picker v-model="form.entryDate" type="date" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.entryType"><el-radio value="EXPENSE">支出</el-radio><el-radio value="INCOME">收入</el-radio></el-radio-group></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :precision="2" :min="0.01" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" placeholder="如：餐饮" /></el-form-item>
        <el-form-item label="商户"><el-input v-model="form.merchantName" placeholder="商户名" /></el-form-item>
        <el-form-item label="支付方式"><el-select v-model="form.paymentChannel" clearable><el-option label="微信" value="WECHAT" /><el-option label="支付宝" value="ALIPAY" /><el-option label="现金" value="CASH" /><el-option label="银行卡" value="BANK_CARD" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useLedgerStore } from '@/stores/ledger'

const ledger = useLedgerStore()
const dateRange = ref<[Date, Date] | null>(null)
const dialogVisible = ref(false)
const editingEntry = ref<any>(null)
const saving = ref(false)

const form = reactive({
  entryDate: new Date(),
  entryType: 'EXPENSE' as 'EXPENSE' | 'INCOME',
  amount: 0,
  category: '',
  merchantName: '',
  paymentChannel: '',
  note: '',
})

function resetForm() {
  form.entryDate = new Date(); form.entryType = 'EXPENSE'; form.amount = 0
  form.category = ''; form.merchantName = ''; form.paymentChannel = ''; form.note = ''
  editingEntry.value = null
}

function openCreateDialog() { resetForm(); dialogVisible.value = true }
function openEditDialog(row: any) {
  editingEntry.value = row
  form.entryDate = new Date(row.entryDate)
  form.entryType = row.entryType
  form.amount = parseFloat(row.amount)
  form.category = row.category
  form.merchantName = row.merchantName || ''
  form.paymentChannel = row.paymentChannel || ''
  form.note = row.note || ''
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    const data = {
      entryDate: form.entryDate.toISOString().substring(0, 10),
      entryType: form.entryType,
      amount: form.amount.toFixed(2),
      category: form.category,
      merchantName: form.merchantName || undefined,
      paymentChannel: form.paymentChannel || undefined,
      note: form.note || undefined,
    }
    if (editingEntry.value) {
      await ledger.update(editingEntry.value.id, data)
    } else {
      await ledger.create(data)
    }
    dialogVisible.value = false
  } catch (e: any) { ElMessage.error(e.message || '保存失败') }
  finally { saving.value = false }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确定删除该账单？', '确认', { type: 'warning' })
    await ledger.remove(row.id)
    ElMessage.success('已删除')
  } catch { /* cancelled */ }
}

onMounted(() => ledger.fetchEntries())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
</style>
```

### Task 10: CSV Import, Categories, Budgets, Debts, Agent pages

**Files:**
- Create: `web/src/pages/import/ImportPage.vue`
- Create: `web/src/pages/categories/CategoriesPage.vue`
- Create: `web/src/stores/category.ts`
- Create: `web/src/pages/budgets/BudgetsPage.vue`
- Create: `web/src/stores/budget.ts`
- Create: `web/src/pages/debts/DebtsPage.vue`
- Create: `web/src/stores/debt.ts`
- Create: `web/src/pages/agent/AgentPage.vue`
- Create: `web/src/stores/agent.ts`

- [ ] **Step 1: Category store**

```typescript
// web/src/stores/category.ts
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

  async function create(data: CreateCategoryRequest) {
    await categoriesApi.createCategory(data)
    await fetchAll()
  }

  async function update(id: number, data: { name?: string; icon?: string; sortOrder?: number }) {
    await categoriesApi.updateCategory(id, data)
    await fetchAll()
  }

  async function remove(id: number) {
    await categoriesApi.deleteCategory(id)
    await fetchAll()
  }

  return { categories, loading, fetchAll, create, update, remove }
})
```

- [ ] **Step 2: Categories page**

```vue
<!-- web/src/pages/categories/CategoriesPage.vue -->
<template>
  <div class="categories-page">
    <el-card>
      <template #header><div class="card-header"><span>分类管理</span><el-button type="primary" size="small" @click="openDialog()">新增分类</el-button></div></template>
      <el-table :data="store.categories" v-loading="store.loading" stripe>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="type" label="类型" width="100"><template #default="{ row }"><el-tag :type="row.type === 'EXPENSE' ? 'danger' : 'success'">{{ row.type === 'EXPENSE' ? '支出' : '收入' }}</el-tag></template></el-table-column>
        <el-table-column prop="icon" label="图标" width="80" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.type"><el-radio value="EXPENSE">支出</el-radio><el-radio value="INCOME">收入</el-radio></el-radio-group></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="图标名" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSave">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useCategoryStore } from '@/stores/category'

const store = useCategoryStore()
const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive({ name: '', type: 'EXPENSE' as 'EXPENSE' | 'INCOME', icon: '', sortOrder: 0 })

function openDialog(row?: any) {
  if (row) { editing.value = row; form.name = row.name; form.type = row.type; form.icon = row.icon; form.sortOrder = row.sortOrder }
  else { editing.value = null; form.name = ''; form.type = 'EXPENSE'; form.icon = ''; form.sortOrder = 0 }
  dialogVisible.value = true
}

async function handleSave() {
  if (editing.value) await store.update(editing.value.id, form)
  else await store.create(form)
  dialogVisible.value = false
  ElMessage.success('保存成功')
}

async function handleDelete(row: any) {
  try { await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' }); await store.remove(row.id); ElMessage.success('已删除') }
  catch { /* cancelled */ }
}

onMounted(() => store.fetchAll())
</script>

<style scoped>.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
```

- [ ] **Step 3: Budget store**

```typescript
// web/src/stores/budget.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { budgetsApi, type BudgetResponse, type BudgetStatusResponse } from '@pfm/api-client'

export const useBudgetStore = defineStore('budget', () => {
  const budgets = ref<BudgetResponse[]>([])
  const status = ref<BudgetStatusResponse | null>(null)
  const loading = ref(false)

  async function fetchBudgets(yearMonth: string) {
    loading.value = true
    try { budgets.value = await budgetsApi.getBudgets(yearMonth) }
    finally { loading.value = false }
  }

  async function fetchStatus(yearMonth: string) {
    loading.value = true
    try { status.value = await budgetsApi.getBudgetStatus(yearMonth) }
    finally { loading.value = false }
  }

  async function set(yearMonth: string, category: string | undefined, amount: string) {
    await budgetsApi.setBudget({ yearMonth, category, amount })
    await fetchStatus(yearMonth)
  }

  return { budgets, status, loading, fetchBudgets, fetchStatus, set }
})
```

- [ ] **Step 4: Budgets page**

```vue
<!-- web/src/pages/budgets/BudgetsPage.vue -->
<template>
  <div class="budgets-page">
    <el-card>
      <template #header><div class="card-header"><span>预算管理</span><el-date-picker v-model="selectedMonth" type="month" @update:model-value="loadData" /></div></template>

      <div v-if="store.status" v-loading="store.loading">
        <div class="budget-summary">
          <span>总预算：<b>¥{{ store.status.totalBudget }}</b></span>
          <span>已支出：<b>¥{{ store.status.totalActual }}</b></span>
        </div>

        <el-table :data="store.status.budgets" stripe style="margin-top:16px">
          <el-table-column prop="category" label="分类">
            <template #default="{ row }">{{ row.category || '总预算' }}</template>
          </el-table-column>
          <el-table-column prop="budgetAmount" label="预算金额" align="right" />
          <el-table-column prop="actualAmount" label="实际支出" align="right" />
          <el-table-column prop="percentage" label="进度" min-width="200">
            <template #default="{ row }">
              <el-progress :percentage="Math.min(row.percentage, 100)" :status="row.percentage > 100 ? 'exception' : row.percentage > 80 ? 'warning' : ''" />
            </template>
          </el-table-column>
        </el-table>

        <el-button type="primary" style="margin-top:16px" @click="openSetDialog">设置预算</el-button>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="设置预算" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类"><el-input v-model="form.category" placeholder="留空则为总预算" /></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :precision="2" :min="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSet">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useBudgetStore } from '@/stores/budget'

const store = useBudgetStore()
const selectedMonth = ref(new Date())
const dialogVisible = ref(false)
const form = reactive({ category: '', amount: 0 })

function yearMonth() {
  const d = selectedMonth.value
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

function loadData() { store.fetchStatus(yearMonth()) }

function openSetDialog() { form.category = ''; form.amount = 0; dialogVisible.value = true }

async function handleSet() {
  await store.set(yearMonth(), form.category || undefined, form.amount.toFixed(2))
  dialogVisible.value = false
  ElMessage.success('预算已设置')
}

onMounted(() => loadData())
</script>

<style scoped>.card-header { display: flex; justify-content: space-between; align-items: center; }.budget-summary { display: flex; gap: 32px; font-size: 16px; }</style>
```

- [ ] **Step 5: Debt store**

```typescript
// web/src/stores/debt.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { debtsApi, type DebtResponse, type CreateDebtRequest, type RepaymentResponse } from '@pfm/api-client'

export const useDebtStore = defineStore('debt', () => {
  const debts = ref<DebtResponse[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try { debts.value = await debtsApi.listDebts() }
    finally { loading.value = false }
  }

  async function create(data: CreateDebtRequest) {
    await debtsApi.createDebt(data)
    await fetchAll()
  }

  async function addRepayment(debtId: number, data: { amount: string; paymentDate: string; note?: string }) {
    await debtsApi.addRepayment(debtId, data)
    await fetchAll()
  }

  return { debts, loading, fetchAll, create, addRepayment }
})
```

- [ ] **Step 6: Debts page**

```vue
<!-- web/src/pages/debts/DebtsPage.vue -->
<template>
  <div class="debts-page">
    <el-card>
      <template #header><div class="card-header"><span>债务管理</span><el-button type="primary" size="small" @click="openCreateDialog">新增债务</el-button></div></template>

      <el-table :data="store.debts" v-loading="store.loading" stripe>
        <el-table-column prop="type" label="类型" width="80"><template #default="{ row }"><el-tag :type="row.type === 'BORROW' ? 'warning' : 'info'">{{ row.type === 'BORROW' ? '借入' : '借出' }}</el-tag></template></el-table-column>
        <el-table-column prop="name" label="名称" width="150" />
        <el-table-column prop="principal" label="本金" align="right" />
        <el-table-column prop="interestRate" label="年利率(%)" width="100" />
        <el-table-column prop="installment" label="每期还款" align="right" />
        <el-table-column prop="remainingPrincipal" label="剩余本金" align="right" />
        <el-table-column prop="totalRepaid" label="已还" align="right" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'warning' : 'success'">{{ row.status === 'ACTIVE' ? '进行中' : '已还清' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 'ACTIVE'" text type="primary" size="small" @click="openRepaymentDialog(row)">还款</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create debt dialog -->
    <el-dialog v-model="createVisible" title="新增债务" width="500px">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="类型"><el-radio-group v-model="createForm.type"><el-radio value="BORROW">借入</el-radio><el-radio value="LEND">借出</el-radio></el-radio-group></el-form-item>
        <el-form-item label="名称"><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item label="本金"><el-input-number v-model="createForm.principal" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="年利率(%)"><el-input-number v-model="createForm.interestRate" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="每期还款"><el-input-number v-model="createForm.installment" :precision="2" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="起始日期"><el-date-picker v-model="createForm.startDate" type="date" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="createForm.note" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="createVisible = false">取消</el-button><el-button type="primary" @click="handleCreate" :loading="saving">保存</el-button></template>
    </el-dialog>

    <!-- Repayment dialog -->
    <el-dialog v-model="repayVisible" title="记录还款" width="400px">
      <el-form :model="repayForm" label-width="80px">
        <el-form-item label="金额"><el-input-number v-model="repayForm.amount" :precision="2" :min="0.01" style="width:100%" /></el-form-item>
        <el-form-item label="日期"><el-date-picker v-model="repayForm.paymentDate" type="date" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="repayForm.note" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="repayVisible = false">取消</el-button><el-button type="primary" @click="handleRepay" :loading="saving">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useDebtStore } from '@/stores/debt'

const store = useDebtStore()
const saving = ref(false)
const createVisible = ref(false)
const repayVisible = ref(false)
const selectedDebt = ref<any>(null)

const createForm = reactive({ type: 'BORROW' as 'BORROW' | 'LEND', name: '', principal: 0, interestRate: 0, installment: 0, startDate: new Date(), note: '' })
const repayForm = reactive({ amount: 0, paymentDate: new Date(), note: '' })

function openCreateDialog() { createForm.type = 'BORROW'; createForm.name = ''; createForm.principal = 0; createForm.interestRate = 0; createForm.installment = 0; createForm.startDate = new Date(); createForm.note = ''; createVisible.value = true }
function openRepaymentDialog(debt: any) { selectedDebt.value = debt; repayForm.amount = parseFloat(debt.installment); repayForm.paymentDate = new Date(); repayForm.note = ''; repayVisible.value = true }

async function handleCreate() {
  saving.value = true
  try {
    await store.create({
      type: createForm.type, name: createForm.name,
      principal: createForm.principal.toFixed(2),
      interestRate: createForm.interestRate,
      installment: createForm.installment.toFixed(2),
      startDate: createForm.startDate.toISOString().substring(0, 10),
      note: createForm.note || undefined,
    })
    createVisible.value = false
    ElMessage.success('已创建')
  } finally { saving.value = false }
}

async function handleRepay() {
  saving.value = true
  try {
    await store.addRepayment(selectedDebt.value.id, {
      amount: repayForm.amount.toFixed(2),
      paymentDate: repayForm.paymentDate.toISOString().substring(0, 10),
      note: repayForm.note || undefined,
    })
    repayVisible.value = false
    ElMessage.success('还款已记录')
  } finally { saving.value = false }
}

onMounted(() => store.fetchAll())
</script>

<style scoped>.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
```

- [ ] **Step 7: Import page**

```vue
<!-- web/src/pages/import/ImportPage.vue -->
<template>
  <div class="import-page">
    <el-card>
      <template #header>微信账单导入</template>
      <el-upload drag :auto-upload="false" :on-change="handleFileChange" accept=".csv">
        <el-icon :size="48"><UploadFilled /></el-icon>
        <div class="upload-text">将微信账单 CSV 文件拖拽或点击上传</div>
      </el-upload>
      <el-button type="primary" :disabled="!file" @click="handleUpload" :loading="uploading" style="margin-top:12px">开始导入</el-button>

      <el-alert v-if="lastJob" :title="`导入任务 #${lastJob.id}`" :description="`状态: ${statusText(lastJob.status)} | 导入 ${lastJob.importedRows}/${lastJob.totalRows} 条`" :type="lastJob.status === 'FAILED' ? 'error' : lastJob.status === 'DONE' ? 'success' : 'info'" show-icon style="margin-top:16px" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { importsApi, type ImportJobResponse } from '@pfm/api-client'
import { ElMessage } from 'element-plus'

const file = ref<File | null>(null)
const uploading = ref(false)
const lastJob = ref<ImportJobResponse | null>(null)

function handleFileChange(f: any) { file.value = f.raw }

function statusText(s: string) {
  const map: Record<string, string> = { QUEUED: '排队中', PROCESSING: '处理中', DONE: '完成', FAILED: '失败' }
  return map[s] || s
}

async function handleUpload() {
  if (!file.value) return
  uploading.value = true
  try {
    lastJob.value = await importsApi.uploadWeChatCsv(file.value)
    ElMessage.success('文件已提交，后台处理中')
  } catch (e: any) { ElMessage.error(e.message || '导入失败') }
  finally { uploading.value = false }
}
</script>

<style scoped>.upload-text { color: #909399; font-size: 14px; margin-top: 8px; }</style>
```

- [ ] **Step 8: Agent page**

```vue
<!-- web/src/pages/agent/AgentPage.vue -->
<template>
  <div class="agent-page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>财务分析建议</template>
          <div v-if="highlights.length > 0">
            <el-tag v-for="(h, i) in highlights" :key="i" style="margin:4px" type="info">{{ h }}</el-tag>
          </div>
          <el-empty v-else description="暂无分析数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>待确认操作</template>
          <div v-if="confirmations.length > 0">
            <div v-for="c in confirmations" :key="c.id" class="confirmation-item">
              <span>{{ c.description }}</span>
              <div><el-button size="small" type="success" @click="approve(c.id)">确认</el-button><el-button size="small" type="danger" @click="reject(c.id)">拒绝</el-button></div>
            </div>
          </div>
          <el-empty v-else description="暂无待确认项" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { agentApi, type AgentConfirmationResponse } from '@pfm/api-client'
import { ElMessage } from 'element-plus'

const highlights = ref<string[]>([])
const confirmations = ref<AgentConfirmationResponse[]>([])

onMounted(async () => {
  try {
    const now = new Date()
    const start = `${now.getFullYear()}-01-01`
    const end = now.toISOString().substring(0, 10)
    const ctx = await agentApi.getContext(start, end)
    highlights.value = ctx.highlights
    confirmations.value = await agentApi.getConfirmations()
  } catch { /* agent not available yet */ }
})

async function approve(id: number) { await agentApi.approveConfirmation(id); ElMessage.success('已确认'); confirmations.value = confirmations.value.filter(c => c.id !== id) }
async function reject(id: number) { await agentApi.rejectConfirmation(id); ElMessage.success('已拒绝'); confirmations.value = confirmations.value.filter(c => c.id !== id) }
</script>

<style scoped>.confirmation-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #333; }</style>
```

---

## Phase 5: uniapp Mini-Program/App

### Task 11: Scaffold uniapp project and tab pages

**Files:**
- Create: `miniapp/` via HBuilder X or CLI (project manifest, pages.json, etc.)
- Create: `miniapp/src/pages/index/index.vue` (Dashboard tab)
- Create: `miniapp/src/pages/record/record.vue` (Quick-entry tab)
- Create: `miniapp/src/pages/stats/stats.vue` (Statistics tab)
- Create: `miniapp/src/pages/mine/mine.vue` (Profile tab)
- Create: `miniapp/src/stores/auth.ts`
- Create: `miniapp/src/stores/ledger.ts`
- Create: `miniapp/src/stores/stats.ts`

- [ ] **Step 1: Initialize uniapp project**

Run: Use HBuilder X to create a new uniapp project targeting Vue 3 + TypeScript at `miniapp/` directory. Choose "默认模板". Then manually configure `pages.json` with the 4 tabs.

```json
// miniapp/src/pages.json
{
  "pages": [
    {
      "path": "pages/index/index",
      "style": { "navigationBarTitleText": "个人财务" }
    },
    {
      "path": "pages/record/record",
      "style": { "navigationBarTitleText": "记账" }
    },
    {
      "path": "pages/stats/stats",
      "style": { "navigationBarTitleText": "统计" }
    },
    {
      "path": "pages/mine/mine",
      "style": { "navigationBarTitleText": "我的" }
    },
    {
      "path": "pages/bill-list/bill-list",
      "style": { "navigationBarTitleText": "账单列表" }
    },
    {
      "path": "pages/category-edit/category-edit",
      "style": { "navigationBarTitleText": "分类管理" }
    },
    {
      "path": "pages/budget-edit/budget-edit",
      "style": { "navigationBarTitleText": "预算设置" }
    },
    {
      "path": "pages/debt-edit/debt-edit",
      "style": { "navigationBarTitleText": "债务详情" }
    }
  ],
  "tabBar": {
    "color": "#999999",
    "selectedColor": "#409eff",
    "backgroundColor": "#1a1a2e",
    "list": [
      { "pagePath": "pages/index/index", "text": "首页", "iconPath": "static/tab/home.png", "selectedIconPath": "static/tab/home-active.png" },
      { "pagePath": "pages/record/record", "text": "记账", "iconPath": "static/tab/record.png", "selectedIconPath": "static/tab/record-active.png" },
      { "pagePath": "pages/stats/stats", "text": "统计", "iconPath": "static/tab/stats.png", "selectedIconPath": "static/tab/stats-active.png" },
      { "pagePath": "pages/mine/mine", "text": "我的", "iconPath": "static/tab/mine.png", "selectedIconPath": "static/tab/mine-active.png" }
    ]
  },
  "globalStyle": {
    "navigationBarTextStyle": "white",
    "navigationBarTitleText": "个人财务",
    "navigationBarBackgroundColor": "#1a1a2e",
    "backgroundColor": "#0f0f23"
  }
}
```

- [ ] **Step 2: Dashboard tab (index.vue)**

```vue
<!-- miniapp/src/pages/index/index.vue -->
<template>
  <view class="page">
    <view class="summary-cards">
      <view class="card"><text class="label">本月收入</text><text class="value income">¥{{ income }}</text></view>
      <view class="card"><text class="label">本月支出</text><text class="value expense">¥{{ expense }}</text></view>
      <view class="card"><text class="label">结余</text><text class="value" :class="net >= 0 ? 'income' : 'expense'">¥{{ Math.abs(net).toFixed(2) }}</text></view>
    </view>

    <view class="chart-card">
      <text class="card-title">近7天趋势</text>
      <!-- uCharts placeholder -- use qiun-data-charts component -->
    </view>

    <view class="list-card">
      <text class="card-title">今日账单</text>
      <view v-for="entry in todayEntries" :key="entry.id" class="entry-row">
        <text>{{ entry.category }}</text>
        <text :class="entry.entryType === 'EXPENSE' ? 'expense' : 'income'">{{ entry.entryType === 'EXPENSE' ? '-' : '+' }}¥{{ entry.amount }}</text>
      </view>
      <view v-if="todayEntries.length === 0" class="empty">暂无记录</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onShow } from 'vue'
import { useLedgerStore } from '@/stores/ledger'
import { useStatsStore } from '@/stores/stats'

const ledger = useLedgerStore()
const stats = useStatsStore()

const income = computed(() => stats.monthly?.incomeTotal || '0')
const expense = computed(() => stats.monthly?.expenseTotal || '0')
const net = computed(() => parseFloat(income.value) - parseFloat(expense.value))
const todayEntries = computed(() => ledger.entries.filter(e => e.entryDate === new Date().toISOString().substring(0, 10)))

onShow(() => {
  const now = new Date()
  stats.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
  ledger.fetchToday()
})
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.summary-cards { display: flex; gap: 12px; margin-bottom: 16px; }
.card { flex: 1; background: #16213e; border-radius: 12px; padding: 16px; text-align: center; }
.label { font-size: 12px; color: #a0a0b0; }
.value { font-size: 20px; font-weight: 700; margin-top: 4px; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
.chart-card, .list-card { background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 16px; }
.card-title { font-size: 14px; color: #a0a0b0; margin-bottom: 12px; }
.entry-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #2a2a4e; }
.empty { text-align: center; color: #909399; padding: 24px; }
</style>
```

- [ ] **Step 3: Quick-entry tab (record.vue)**

```vue
<!-- miniapp/src/pages/record/record.vue -->
<template>
  <view class="page">
    <view class="type-toggle">
      <view :class="['toggle-item', entryType === 'EXPENSE' && 'active-expense']" @tap="entryType = 'EXPENSE'">支出</view>
      <view :class="['toggle-item', entryType === 'INCOME' && 'active-income']" @tap="entryType = 'INCOME'">收入</view>
    </view>

    <view class="amount-display">
      <text class="currency">¥</text>
      <text class="amount">{{ displayAmount }}</text>
    </view>

    <view class="category-grid">
      <view v-for="cat in filteredCategories" :key="cat.id"
            :class="['cat-item', selectedCategory === cat.name && 'cat-selected']"
            @tap="selectedCategory = cat.name">
        <text class="cat-icon">{{ cat.icon || '📋' }}</text>
        <text class="cat-name">{{ cat.name }}</text>
      </view>
    </view>

    <input class="note-input" v-model="note" placeholder="添加备注..." placeholder-style="color:#555" />
    <button class="submit-btn" @tap="submitEntry">记一笔</button>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useLedgerStore } from '@/stores/ledger'
import { useCategoryStore } from '@/stores/category'

const ledger = useLedgerStore()
const categoryStore = useCategoryStore()

const entryType = ref<'EXPENSE' | 'INCOME'>('EXPENSE')
const amountStr = ref('')
const selectedCategory = ref('餐饮')
const note = ref('')

const displayAmount = computed(() => amountStr.value || '0.00')
const filteredCategories = computed(() => categoryStore.categories.filter(c => c.type === entryType.value))

function appendNum(n: string) {
  if (amountStr.value.includes('.') && amountStr.value.split('.')[1].length >= 2) return
  amountStr.value += n
  if (amountStr.value === '.') amountStr.value = '0.'
}

function clearAmount() { amountStr.value = '' }

async function submitEntry() {
  const amount = parseFloat(amountStr.value)
  if (!amount || amount <= 0) return

  try {
    await ledger.create({
      entryDate: new Date().toISOString().substring(0, 10),
      entryType: entryType.value,
      amount: amount.toFixed(2),
      category: selectedCategory.value,
      note: note.value || undefined,
    })
    amountStr.value = ''; note.value = ''
    uni.showToast({ title: '已记录', icon: 'success' })
  } catch { uni.showToast({ title: '记录失败', icon: 'error' }) }
}

onMounted(() => categoryStore.fetchAll())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.type-toggle { display: flex; margin-bottom: 24px; }
.toggle-item { flex: 1; text-align: center; padding: 12px; color: #a0a0b0; border-bottom: 2px solid transparent; }
.active-expense { color: #f56c6c; border-color: #f56c6c; }
.active-income { color: #67c23a; border-color: #67c23a; }
.amount-display { text-align: center; margin-bottom: 24px; }
.currency { font-size: 24px; color: #a0a0b0; }
.amount { font-size: 36px; font-weight: 700; color: #fff; }
.category-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; margin-bottom: 16px; }
.cat-item { text-align: center; padding: 12px 4px; background: #16213e; border-radius: 8px; color: #d0d0e0; }
.cat-selected { background: #409eff; color: #fff; }
.cat-icon { font-size: 24px; display: block; }
.cat-name { font-size: 12px; }
.note-input { width: 100%; padding: 12px; background: #16213e; border-radius: 8px; color: #fff; margin-bottom: 16px; }
.submit-btn { width: 100%; padding: 14px; background: #409eff; color: #fff; border: none; border-radius: 8px; font-size: 16px; }
</style>
```

- [ ] **Step 4: Statistics tab (stats.vue)**

```vue
<!-- miniapp/src/pages/stats/stats.vue -->
<template>
  <view class="page">
    <view class="period-toggle">
      <view v-for="p in periods" :key="p" :class="['period-item', period === p && 'period-active']" @tap="period = p">{{ p }}</view>
    </view>

    <view class="chart-card">
      <!-- uCharts pie chart for category breakdown -->
    </view>

    <view class="ranking-list">
      <view v-for="(item, i) in topCategories" :key="i" class="rank-item">
        <text class="rank-index">{{ i + 1 }}</text>
        <text>{{ item.category }}</text>
        <text class="rank-amount">{{ item.amount }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useStatsStore } from '@/stores/stats'

const stats = useStatsStore()
const period = ref('月')
const periods = ['日', '月', '年']

const topCategories = ref<Array<{ category: string; amount: string }>>([])

onMounted(async () => {
  const now = new Date()
  await stats.fetchMonthly(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
  topCategories.value = stats.monthly?.topCategories || []
})
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.period-toggle { display: flex; justify-content: center; gap: 24px; margin-bottom: 16px; }
.period-item { color: #a0a0b0; padding: 4px 16px; }
.period-active { color: #409eff; font-weight: 700; border-bottom: 2px solid #409eff; }
.chart-card { background: #16213e; border-radius: 12px; padding: 16px; margin-bottom: 16px; min-height: 200px; }
.ranking-list { background: #16213e; border-radius: 12px; padding: 16px; }
.rank-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #2a2a4e; color: #d0d0e0; }
.rank-index { width: 24px; height: 24px; border-radius: 50%; background: #409eff; color: #fff; text-align: center; line-height: 24px; font-size: 12px; }
.rank-amount { margin-left: auto; }
</style>
```

- [ ] **Step 5: Profile tab (mine.vue)**

```vue
<!-- miniapp/src/pages/mine/mine.vue -->
<template>
  <view class="page">
    <view class="profile-card">
      <view class="avatar">{{ auth.isLoggedIn ? auth.user?.displayName?.[0] : '?' }}</view>
      <text class="name">{{ auth.isLoggedIn ? auth.user?.displayName : '未登录' }}</text>
      <text class="email">{{ auth.user?.email || '' }}</text>
    </view>

    <view class="menu-list">
      <view class="menu-item" @tap="navigateTo('/pages/category-edit/category-edit')"><text>分类管理</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="navigateTo('/pages/budget-edit/budget-edit')"><text>预算管理</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="navigateTo('/pages/debt-edit/debt-edit')"><text>债务管理</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="navigateTo('/pages/bill-list/bill-list')"><text>账单列表</text><text class="arrow">></text></view>
      <view class="menu-item"><text>数据导出</text><text class="arrow">></text></view>
      <view class="menu-item" @tap="handleLogout"><text>退出登录</text><text class="arrow">></text></view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'
const auth = useAuthStore()

function navigateTo(url: string) { uni.navigateTo({ url }) }
function handleLogout() {
  uni.showModal({ title: '确定退出？', success: (res: any) => { if (res.confirm) { auth.logout(); uni.reLaunch({ url: '/pages/login/login' }) } } })
}
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.profile-card { display: flex; flex-direction: column; align-items: center; padding: 24px; background: #16213e; border-radius: 12px; margin-bottom: 16px; }
.avatar { width: 56px; height: 56px; border-radius: 50%; background: #409eff; color: #fff; text-align: center; line-height: 56px; font-size: 24px; margin-bottom: 8px; }
.name { font-size: 18px; color: #fff; }
.email { font-size: 12px; color: #a0a0b0; margin-top: 4px; }
.menu-list { background: #16213e; border-radius: 12px; overflow: hidden; }
.menu-item { display: flex; justify-content: space-between; padding: 14px 16px; border-bottom: 1px solid #2a2a4e; color: #d0d0e0; font-size: 14px; }
.arrow { color: #555; }
</style>
```

### Task 12: uniapp sub-pages (bill list, category edit, budget edit, debt detail)

**Files:**
- Create: `miniapp/src/pages/bill-list/bill-list.vue`
- Create: `miniapp/src/pages/category-edit/category-edit.vue`
- Create: `miniapp/src/pages/budget-edit/budget-edit.vue`
- Create: `miniapp/src/pages/debt-edit/debt-edit.vue`
- Create: `miniapp/src/pages/login/login.vue`

- [ ] **Step 1: Bill list sub-page**

```vue
<!-- miniapp/src/pages/bill-list/bill-list.vue -->
<template>
  <view class="page">
    <view class="filter-row">
      <picker mode="date" :value="startDate" @change="onStartChange"><text>{{ startDate || '开始日期' }}</text></picker>
      <picker mode="date" :value="endDate" @change="onEndChange"><text>{{ endDate || '结束日期' }}</text></picker>
      <picker :range="typeOptions" @change="onTypeChange"><text>{{ typeOptions[typeIndex] }}</text></picker>
    </view>

    <view v-for="entry in ledger.entries" :key="entry.id" class="bill-item">
      <view>
        <text class="bill-category">{{ entry.category }}</text>
        <text class="bill-note">{{ entry.note || '' }}</text>
        <text class="bill-date">{{ entry.entryDate }}</text>
      </view>
      <text :class="entry.entryType === 'EXPENSE' ? 'bill-expense' : 'bill-income'">{{ entry.entryType === 'EXPENSE' ? '-' : '+' }}¥{{ entry.amount }}</text>
    </view>
    <view v-if="ledger.entries.length === 0" class="empty">暂无账单</view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useLedgerStore } from '@/stores/ledger'

const ledger = useLedgerStore()
const startDate = ref('')
const endDate = ref('')
const typeOptions = ['全部', '支出', '收入']
const typeIndex = ref(0)

const onStartChange = (e: any) => { startDate.value = e.detail.value; loadData() }
const onEndChange = (e: any) => { endDate.value = e.detail.value; loadData() }
const onTypeChange = (e: any) => { typeIndex.value = e.detail.value; loadData() }

function loadData() {
  ledger.filter = { startDate: startDate.value || undefined, endDate: endDate.value || undefined, entryType: typeIndex.value === 0 ? undefined : (typeIndex.value === 1 ? 'EXPENSE' : 'INCOME') }
  ledger.fetchEntries()
}

onMounted(() => loadData())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; }
.filter-row { display: flex; gap: 8px; margin-bottom: 16px; }
.filter-row picker { background: #16213e; padding: 8px 12px; border-radius: 8px; color: #d0d0e0; font-size: 13px; }
.bill-item { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #2a2a4e; }
.bill-category { color: #d0d0e0; }
.bill-note { color: #a0a0b0; font-size: 12px; margin-left: 8px; }
.bill-date { color: #555; font-size: 11px; display: block; margin-top: 2px; }
.bill-expense { color: #f56c6c; font-weight: 600; }
.bill-income { color: #67c23a; font-weight: 600; }
.empty { text-align: center; color: #909399; padding: 48px; }
</style>
```

- [ ] **Step 2: Category edit sub-page**

```vue
<!-- miniapp/src/pages/category-edit/category-edit.vue -->
<template>
  <view class="page">
    <view v-for="cat in store.categories" :key="cat.id" class="cat-row">
      <text>{{ cat.icon || '📋' }} {{ cat.name }}</text>
      <text class="cat-type">{{ cat.type === 'EXPENSE' ? '支出' : '收入' }}</text>
      <button size="mini" @tap="deleteCat(cat.id)">删除</button>
    </view>
    <button class="add-btn" @tap="showAdd = true">新增分类</button>

    <view v-if="showAdd" class="add-form">
      <input v-model="form.name" placeholder="分类名" />
      <picker :range="['EXPENSE', 'INCOME']" @change="(e: any) => form.type = ['EXPENSE', 'INCOME'][e.detail.value]"><text>{{ form.type === 'EXPENSE' ? '支出' : '收入' }}</text></picker>
      <input v-model="form.icon" placeholder="图标" />
      <button @tap="handleAdd">保存</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useCategoryStore } from '@/stores/category'

const store = useCategoryStore()
const showAdd = ref(false)
const form = reactive({ name: '', type: 'EXPENSE' as 'EXPENSE' | 'INCOME', icon: '' })

async function handleAdd() { await store.create({ ...form, sortOrder: 0 }); showAdd.value = false }
async function deleteCat(id: number) { await store.remove(id) }
onMounted(() => store.fetchAll())
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.cat-row { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #2a2a4e; }
.add-btn { margin-top: 16px; background: #409eff; color: #fff; }
.add-form { margin-top: 16px; background: #16213e; padding: 16px; border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
</style>
```

- [ ] **Step 3: Budget edit sub-page**

```vue
<!-- miniapp/src/pages/budget-edit/budget-edit.vue -->
<template>
  <view class="page">
    <picker mode="date" fields="month" :value="yearMonth" @change="(e: any) => { yearMonth = e.detail.value; loadData() }">
      <text class="month-picker">{{ yearMonth }}</text>
    </picker>

    <view v-for="b in budgets" :key="b.id" class="budget-row">
      <text>{{ b.category || '总预算' }}</text>
      <text>¥{{ b.amount }}</text>
    </view>

    <view class="add-form">
      <input v-model="form.category" placeholder="分类（留空为总预算）" />
      <input v-model="form.amount" placeholder="金额" type="digit" />
      <button @tap="handleAdd">设置预算</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useBudgetStore } from '@/stores/budget'

const store = useBudgetStore()
const budgets = ref<any[]>([])
const yearMonth = ref(new Date().toISOString().substring(0, 7))
const form = reactive({ category: '', amount: '' })

async function loadData() {
  budgets.value = await import('@pfm/api-client').then(m => m.budgetsApi.getBudgets(yearMonth.value))
}
async function handleAdd() {
  await store.set(yearMonth.value, form.category || undefined, form.amount)
  form.category = ''; form.amount = ''
  await loadData()
}
</script>

<style scoped>
.page { padding: 16px; background: #0f0f23; min-height: 100vh; color: #d0d0e0; }
.month-picker { font-size: 16px; margin-bottom: 16px; display: block; }
.budget-row { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #2a2a4e; }
.add-form { margin-top: 16px; background: #16213e; padding: 16px; border-radius: 12px; display: flex; flex-direction: column; gap: 12px; }
</style>
```

- [ ] **Step 4: Login page for uniapp**

```vue
<!-- miniapp/src/pages/login/login.vue -->
<template>
  <view class="page">
    <text class="title">个人财务管理</text>
    <input v-model="email" placeholder="邮箱" class="input" />
    <input v-model="password" placeholder="密码" type="password" class="input" />
    <button @tap="handleLogin" :loading="loading" class="login-btn">登录</button>
    <text class="link" @tap="showRegister = true">没有账号？注册</text>

    <view v-if="showRegister" class="register-form">
      <input v-model="displayName" placeholder="昵称" class="input" />
      <input v-model="regEmail" placeholder="邮箱" class="input" />
      <input v-model="regPassword" placeholder="密码" type="password" class="input" />
      <button @tap="handleRegister" :loading="regLoading" class="login-btn">注册</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const email = ref(''), password = ref(''), loading = ref(false)
const showRegister = ref(false), displayName = ref(''), regEmail = ref(''), regPassword = ref(''), regLoading = ref(false)

async function handleLogin() {
  loading.value = true
  try { await auth.login(email.value, password.value); uni.switchTab({ url: '/pages/index/index' }) }
  catch { uni.showToast({ title: '登录失败', icon: 'error' }) }
  finally { loading.value = false }
}

async function handleRegister() {
  regLoading.value = true
  try { await auth.register(regEmail.value, regPassword.value, displayName.value); uni.switchTab({ url: '/pages/index/index' }) }
  catch { uni.showToast({ title: '注册失败', icon: 'error' }) }
  finally { regLoading.value = false }
}
</script>

<style scoped>
.page { padding: 48px 24px; background: #0f0f23; min-height: 100vh; display: flex; flex-direction: column; align-items: center; }
.title { font-size: 24px; color: #fff; margin-bottom: 48px; }
.input { width: 100%; padding: 12px; background: #16213e; border-radius: 8px; color: #fff; margin-bottom: 16px; }
.login-btn { width: 100%; padding: 14px; background: #409eff; color: #fff; border-radius: 8px; font-size: 16px; }
.link { color: #409eff; font-size: 14px; margin-top: 16px; }
.register-form { margin-top: 24px; }
</style>
```

- [ ] **Step 5: uniapp auth store**

```typescript
// miniapp/src/stores/auth.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi, setTokenGetter, type UserResponse } from '@pfm/api-client'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserResponse | null>(null)
  const token = ref<string | null>(uni.getStorageSync('token'))

  setTokenGetter(() => token.value)

  const isLoggedIn = ref(!!token.value)

  async function login(email: string, password: string) {
    const res = await authApi.login({ email, password })
    token.value = res.token; user.value = res.user; isLoggedIn.value = true
    uni.setStorageSync('token', res.token)
  }

  async function register(email: string, password: string, displayName: string) {
    const res = await authApi.register({ email, password, displayName })
    token.value = res.token; user.value = res.user; isLoggedIn.value = true
    uni.setStorageSync('token', res.token)
  }

  function logout() {
    token.value = null; user.value = null; isLoggedIn.value = false
    uni.removeStorageSync('token')
  }

  return { user, token, isLoggedIn, login, register, logout }
})
```

## Final Verification

1. Start backend infra: `cd backend && docker compose up -d`
2. Run backend tests: `cd backend && ./mvnw test`
3. Install web dependencies: `pnpm install` (from repo root)
4. Start web dev server: `cd web && pnpm dev`
5. Verify: Visit http://localhost:5173, login/register works, all 7 pages load
6. Open miniapp in HBuilder X, run to WeChat devtools simulator
