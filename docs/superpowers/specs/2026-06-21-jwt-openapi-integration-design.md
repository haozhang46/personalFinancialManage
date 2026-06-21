# JWT + OpenAPI Integration & Frontend Split Design

**Date:** 2026-06-21  
**Status:** Approved  
**Supersedes execution details in:** `2026-06-18-frontend-migration-design.md` (same goals; this doc records merge strategy and single-round delivery scope)

## Goal

Merge the completed JWT + OpenAPI backend work from `.worktrees/frontend-migration` into `main`, wire `personalFinancialManageUI` for real auth and API codegen, and remove all frontend code from `personalFinancialManage` in the same delivery round.

## Context

| Repo | Current state |
|------|---------------|
| `personalFinancialManage` (`main`) | Category/Budget/Debt APIs use `X-User-Id`; no auth/security/springdoc |
| `personalFinancialManage` (worktree `frontend-migration`, commit `510b851`) | Full JWT auth, `@CurrentUser`, SpringDoc, tests passing |
| `personalFinancialManageUI` | Web + miniapp + api-client migrated; manual types; no codegen output; no Vite proxy |

The worktree contains 8 commits ahead of `main`. The `feature/frontend-migration` branch is incomplete (only 4 commits); **do not merge that branch directly**.

## Decisions

| Topic | Choice |
|-------|--------|
| Backend merge source | Worktree commits (`dc47597` … `510b851`), not `feature/frontend-migration` branch |
| Delivery scope | Backend merge + UI codegen/proxy + smoke test + backend repo frontend removal — **single round** |
| Auth | JWT register/login; all `/api/**` except auth require Bearer token |
| API contract sync | SpringDoc `/v3/api-docs` → `openapi-typescript` in UI repo |
| UI pages | Keep existing Vue/uniapp pages; codegen replaces hand-written types only |
| Out of scope | ledger, import, analytics, agent controllers; WeChat production config; agent API key auth |

## Architecture

### Backend (`personalFinancialManage` after merge)

```
src/main/java/com/pfm/backend/
├── auth/           register, login (AuthService, AuthController, UserMapper)
├── security/       JwtTokenProvider, JwtAuthenticationFilter, SecurityConfig, @CurrentUser
├── common/web/     ApiError, GlobalExceptionHandler
├── config/         OpenApiConfig, PasswordEncoderConfig, WebMvcConfig
├── category/       CRUD — @CurrentUser Long userId
├── budget/         CRUD + status — @CurrentUser
└── debt/           CRUD + repayments — @CurrentUser
```

### Frontend (`personalFinancialManageUI`)

```
packages/api-client/
├── src/generated/schema.ts   ← openapi-typescript output (committed after generate)
├── src/client.ts             ← Bearer injection, 401 redirect (unchanged)
└── src/endpoints/            ← thin wrappers; types from generated/schema.ts

web/vite.config.ts            ← proxy /api → http://localhost:8080
```

### Security rules

| Path | Access |
|------|--------|
| `POST /api/auth/register`, `POST /api/auth/login` | Public |
| `/v3/api-docs/**`, `/swagger-ui/**` | Public |
| `/api/**` | JWT required (`Authorization: Bearer <token>`) |

Unauthenticated requests to protected endpoints return **401**.

### Error format

```json
{ "code": "VALIDATION_ERROR", "message": "...", "details": ["field: error"] }
```

## Merge strategy

1. Create branch `feature/jwt-openapi-integration` from `main`.
2. Merge or cherry-pick worktree commits (`510b851` and ancestors) onto the branch.
3. Run `./mvnw test`; fix any conflicts (controllers, tests, `pom.xml`, `application.yml`).
4. Merge branch into `main`.

**Do not re-implement** Tasks 1–7 from `2026-06-18-frontend-migration.md`; they already exist in the worktree.

## UI integration (Tasks 9–10)

1. Start backend locally (`docker compose up -d`, `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`).
2. Run `pnpm generate:api` in `personalFinancialManageUI` (reads live `/v3/api-docs` or checked-in `openapi/openapi.json` snapshot — prefer live generate, commit output).
3. Update `packages/api-client/src/endpoints/*.ts` to import types from `generated/schema.ts`.
4. Remove `packages/api-client/src/types/*.ts` after endpoints compile.
5. Add Vite dev proxy in `web/vite.config.ts`:

```typescript
server: {
  port: 5173,
  proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } },
},
```

6. Smoke test: register → login → categories list/create at http://localhost:5173.

## Backend repo cleanup (Task 11)

Remove from `personalFinancialManage`:

- `web/`, `miniapp/`, `packages/`
- `pnpm-workspace.yaml`, `pnpm-lock.yaml`, root `node_modules/` if present

Update `README.md` and `CLAUDE.md` to state frontend lives in sibling repo `personalFinancialManageUI`.

## Testing

| Layer | Command / check |
|-------|-----------------|
| Backend unit/integration | `./mvnw test` |
| Auth flow | `AuthControllerIntegrationTest`: register → login → authenticated category access |
| Existing APIs | Category/Budget/Debt tests use `JwtTestSupport.register()` + Bearer header, not `X-User-Id` |
| api-client types | `pnpm --filter @pfm/api-client exec tsc --noEmit` |
| web build | `pnpm --filter @pfm/web build` |
| Manual smoke | Login page → categories CRUD via proxied API |

## Verification checklist (done condition)

- [ ] No `@RequestHeader("X-User-Id")` remains in backend controllers
- [ ] `./mvnw test` passes on `main`
- [ ] `packages/api-client/src/generated/schema.ts` exists and endpoints compile without hand-written `types/`
- [ ] `pnpm --filter @pfm/web build` passes
- [ ] Manual smoke: register/login + categories CRUD works
- [ ] Backend repo has no `web/`, `miniapp/`, or `packages/` directories

## Risks and mitigations

| Risk | Mitigation |
|------|------------|
| Worktree detached HEAD | Branch from worktree tip before merge |
| OpenAPI spec drift vs UI | Regenerate from running backend; commit `schema.ts` |
| Duplicate frontend in both repos | Task 11 in same round removes backend copy |
| Tests fail after merge | Re-run full suite; use `JwtTestSupport` pattern from worktree |

## Deferred (explicitly not in this round)

- Ledger, import, analytics, agent backend modules
- WeChat mini-program production domain / env config
- Replacing hand-written Vue page logic with generated clients beyond types
