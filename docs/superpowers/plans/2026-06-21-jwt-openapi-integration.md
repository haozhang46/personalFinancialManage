# JWT + OpenAPI Integration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Merge completed JWT + OpenAPI backend work into `main`, wire `personalFinancialManageUI` with OpenAPI codegen and dev proxy, and remove frontend code from the backend repo in one delivery round.

**Architecture:** Reuse `.worktrees/frontend-migration` commits (`510b851`) as the backend source of truth—do not re-implement. UI repo switches api-client from hand-written `types/` to `openapi-typescript` output from SpringDoc. Backend repo becomes Java-only after cleanup.

**Tech Stack:** Java 21, Spring Boot 3.3.5, Spring Security, JJWT 0.12, SpringDoc 2.6, Vue 3, Vite, openapi-typescript, pnpm

**Spec:** `docs/superpowers/specs/2026-06-21-jwt-openapi-integration-design.md`

---

## File Map

| Repo | Path | Responsibility |
|------|------|----------------|
| backend | `.worktrees/frontend-migration/` (source) | JWT auth, security, OpenAPI, migrated controllers |
| backend | `feature/jwt-openapi-integration` branch | Integration branch merged to main |
| UI | `packages/api-client/src/generated/schema.ts` | openapi-typescript output |
| UI | `packages/api-client/src/endpoints/*.ts` | Thin wrappers importing generated types |
| UI | `web/vite.config.ts` | Dev proxy `/api` → `:8080` |
| backend | `README.md`, `CLAUDE.md` | Point frontend to sibling UI repo |

---

### Task 1: Branch and verify backend JWT integration

**Files:**
- Create branch: `feature/jwt-openapi-integration` at commit `510b851`
- Verify: all files under `src/main/java/com/pfm/backend/{auth,security,common,config}/`
- Verify: controllers use `@CurrentUser`, not `X-User-Id`
- Test: `./mvnw test`

**Context:** Worktree at `/Users/hz/Desktop/fe/personalFinancialManage/.worktrees/frontend-migration` (detached HEAD `510b851`) already contains 8 commits with full JWT + OpenAPI. Do **not** merge incomplete `feature/frontend-migration` branch.

- [ ] **Step 1: Create integration branch from worktree tip**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManage
git branch feature/jwt-openapi-integration 510b851
git worktree add .worktrees/jwt-openapi-integration feature/jwt-openapi-integration
cd .worktrees/jwt-openapi-integration
```

- [ ] **Step 2: Verify no X-User-Id remains**

```bash
rg 'X-User-Id' src/main/java src/test/java
```

Expected: no matches in controllers or integration tests.

- [ ] **Step 3: Run full backend test suite**

```bash
./mvnw test
```

Expected: ALL PASS (ContextLoad, Auth, Category, Budget, Debt, Security, OpenApi, GlobalExceptionHandler).

- [ ] **Step 4: Commit** (only if conflict fixes were needed)

```bash
git commit -m "feat: integrate JWT auth, OpenAPI, and @CurrentUser migration"
```

---

### Task 2: OpenAPI codegen and api-client type migration

**Files:**
- Modify: `/Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/package.json`
- Create: `/Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/src/generated/schema.ts`
- Modify: `/Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/src/endpoints/*.ts`
- Modify: `/Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/src/index.ts`
- Delete: `/Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/src/types/*.ts`

**Context:** Backend must be running for live codegen, OR export spec first:

```bash
# From backend worktree (after Task 1)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local &
curl -s http://localhost:8080/v3/api-docs -o /Users/hz/Desktop/fe/personalFinancialManageUI/packages/api-client/openapi/openapi.json
```

- [ ] **Step 1: Update generate script to prefer live URL with file fallback**

```json
"generate": "openapi-typescript http://localhost:8080/v3/api-docs -o src/generated/schema.ts || openapi-typescript ./openapi/openapi.json -o src/generated/schema.ts"
```

- [ ] **Step 2: Run codegen**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManageUI
pnpm generate:api
```

Expected: `packages/api-client/src/generated/schema.ts` created.

- [ ] **Step 3: Update endpoints to use generated types**

Example `categories.ts`:

```typescript
import { get, post, put, del } from '../client'
import type { components } from '../generated/schema'

type CategoryResponse = components['schemas']['CategoryResponse']
type CreateCategoryRequest = components['schemas']['CreateCategoryRequest']
type UpdateCategoryRequest = components['schemas']['UpdateCategoryRequest']

export function listCategories() { return get<CategoryResponse[]>('/categories') }
export function createCategory(data: CreateCategoryRequest) { return post<CategoryResponse>('/categories', data) }
export function updateCategory(id: number, data: UpdateCategoryRequest) { return put<CategoryResponse>(`/categories/${id}`, data) }
export function deleteCategory(id: number) { return del<void>(`/categories/${id}`) }
```

Apply same pattern to `auth.ts`, `budgets.ts`, `debts.ts`. For ledger/import/analytics/agent endpoints (not yet in OpenAPI), keep local type aliases at bottom of each endpoint file or a single `packages/api-client/src/legacy-types.ts`—do **not** block on missing backend APIs.

- [ ] **Step 4: Update index.ts**

```typescript
export type { components, paths } from './generated/schema'
export { setTokenGetter, ApiError } from './client'
export * as authApi from './endpoints/auth'
// ... rest unchanged
```

Remove `export * from './types'`.

- [ ] **Step 5: Delete hand-written types directory**

```bash
rm -rf packages/api-client/src/types
```

- [ ] **Step 6: Typecheck**

```bash
pnpm --filter @pfm/api-client exec tsc --noEmit
```

Expected: PASS.

- [ ] **Step 7: Commit in UI repo**

```bash
git add packages/api-client/
git commit -m "feat: migrate api-client to openapi-typescript generated types"
```

---

### Task 3: Vite dev proxy and web build

**Files:**
- Modify: `/Users/hz/Desktop/fe/personalFinancialManageUI/web/vite.config.ts`

- [ ] **Step 1: Add proxy**

```typescript
export default defineConfig({
  // ... existing plugins/resolve
  server: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
})
```

- [ ] **Step 2: Build web**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManageUI
pnpm --filter @pfm/web build
```

Expected: PASS.

- [ ] **Step 3: Commit**

```bash
git add web/vite.config.ts
git commit -m "feat: proxy /api to backend during dev"
```

---

### Task 4: Remove frontend from backend repo

**Files:**
- Delete: `web/`, `miniapp/`, `packages/`, `pnpm-workspace.yaml`, `pnpm-lock.yaml`, `node_modules/`
- Modify: `README.md`, `CLAUDE.md`

Run from backend integration worktree:

- [ ] **Step 1: Remove frontend directories**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManage/.worktrees/jwt-openapi-integration
rm -rf web miniapp packages node_modules pnpm-workspace.yaml pnpm-lock.yaml
```

- [ ] **Step 2: Update README.md**

```markdown
# Personal Finance Platform (Backend)

Spring Boot API for personal finance management. Frontend lives in sibling repo [`personalFinancialManageUI`](../personalFinancialManageUI).

## Run

\`\`\`bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
./mvnw test
\`\`\`
```

- [ ] **Step 3: Update CLAUDE.md** — note frontend moved to `personalFinancialManageUI`.

- [ ] **Step 4: Verify backend tests still pass**

```bash
./mvnw test
```

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "chore: remove frontend from backend repo, moved to personalFinancialManageUI"
```

---

### Task 5: Final verification

- [ ] **Step 1: Backend checklist**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManage/.worktrees/jwt-openapi-integration
rg 'X-User-Id' src/ || echo "OK: no X-User-Id"
./mvnw test
test ! -d web && test ! -d miniapp && echo "OK: frontend removed"
```

- [ ] **Step 2: UI checklist**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManageUI
test -f packages/api-client/src/generated/schema.ts && echo "OK: schema generated"
pnpm --filter @pfm/api-client exec tsc --noEmit
pnpm --filter @pfm/web build
```

- [ ] **Step 3: Manual smoke** (document result)

Start backend + `pnpm dev:web`, register at `/login`, navigate to `/categories`, create one category.

- [ ] **Step 4: Merge backend branch to main** (after user approval)

```bash
cd /Users/hz/Desktop/fe/personalFinancialManage
git checkout main
git merge feature/jwt-openapi-integration
```

---

## Out of Scope

- ledger/import/analytics/agent backend controllers
- WeChat mini-program production config
- Replacing Vue page implementations beyond type migration
