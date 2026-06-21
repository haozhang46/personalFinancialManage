# Frontend Migration & OpenAPI Codegen Design

## Overview

Split the frontend monorepo (`web/`, `miniapp/`, `packages/api-client/`) from `personalFinancialManage` into a new independent repository `personalFinancialManageUI`. Implement JWT authentication in the backend before migration so the UI uses real login/register. Add SpringDoc OpenAPI and generate TypeScript types via `openapi-typescript` in the UI repo.

## Decisions

| Topic | Choice |
|-------|--------|
| Frontend location | New repo `personalFinancialManageUI` (pnpm workspace) |
| Packages to migrate | `web/`, `miniapp/`, `packages/api-client/` |
| Backend repo after migration | Remove all frontend code; Java backend only |
| API sync | SpringDoc `/v3/api-docs` + `openapi-typescript` codegen |
| Auth | JWT (register/login) before UI migration; no `X-User-Id` stub |
| UI pages | Keep existing hand-written Vue/uniapp pages; codegen replaces types only |

## Repository Structure

```
personalFinancialManage/          # Backend only (after cleanup)
├── pom.xml
├── src/main/java/com/pfm/backend/
│   ├── auth/                     # NEW: register, login
│   ├── security/                 # NEW: JWT filter, SecurityConfig
│   ├── common/                   # NEW: ApiError, exception handler
│   ├── category/, budget/, debt/ # Existing, JWT-protected
│   └── ...
└── docker-compose.yml

personalFinancialManageUI/        # New frontend monorepo
├── pnpm-workspace.yaml
├── packages/api-client/
│   ├── src/generated/schema.ts   # openapi-typescript output
│   ├── src/client.ts             # token injection, 401 redirect
│   └── src/endpoints/            # thin wrappers for stores
├── web/                          # Vue3 admin
└── miniapp/                      # uniapp
```

## Backend: JWT Auth

### Endpoints

- `POST /api/auth/register` → 201 `AuthResponse`
- `POST /api/auth/login` → 200 `AuthResponse`

```json
{
  "token": "eyJ...",
  "user": { "id": 1, "email": "a@b.com", "displayName": "User" }
}
```

### Security Rules

| Path | Access |
|------|--------|
| `POST /api/auth/register`, `POST /api/auth/login` | Public |
| `/v3/api-docs/**`, `/swagger-ui/**` | Public (local profile) |
| `/api/**` | JWT required |

### Controller Migration

Replace `@RequestHeader("X-User-Id") Long userId` with authenticated user ID from JWT (via `@AuthenticationPrincipal Long userId` or custom `@CurrentUser` resolver). Update all integration tests to obtain token via register/login.

### Dependencies

- `spring-boot-starter-security`
- `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.12.x)
- `springdoc-openapi-starter-webmvc-ui` (2.x)

## Backend: OpenAPI

- Expose `GET /v3/api-docs` (JSON)
- Configure Bearer JWT security scheme globally
- Annotate controllers with `@Tag`, DTOs with `@Schema`

## Frontend: Codegen Pipeline

```bash
# Requires backend running on :8080
pnpm generate:api
# → openapi-typescript http://localhost:8080/v3/api-docs -o packages/api-client/src/generated/schema.ts
```

Hand-written `packages/api-client/src/types/*.ts` removed after codegen. Endpoint wrappers import types from `generated/schema.ts`.

### client.ts Responsibilities (not generated)

- `setTokenGetter()` for Pinia auth store
- 401 → redirect `/login`
- `ApiError` normalization
- `upload()` for multipart imports

## Frontend: Dev Workflow

```bash
# Backend
docker compose up -d && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# UI
pnpm install && pnpm generate:api && pnpm --filter @pfm/web dev
```

Vite proxy: `/api` → `http://localhost:8080`

## Error Format

```json
{ "code": "VALIDATION_ERROR", "message": "...", "details": ["field: error"] }
```

## Implementation Phases

1. Backend JWT auth + SecurityConfig
2. Refactor existing controllers + tests to JWT
3. SpringDoc OpenAPI
4. Initialize `personalFinancialManageUI`, migrate frontend files
5. Wire openapi-typescript codegen
6. Remove frontend from backend repo

## Testing

| Layer | Tests |
|-------|-------|
| Auth | `AuthControllerIntegrationTest`: register → login → authenticated category access |
| Existing APIs | Integration tests use Bearer token, not `X-User-Id` |
| api-client | `tsc --noEmit` after codegen |
| web | Manual smoke: login → categories CRUD |

## Out of Scope

- Implementing ledger/imports/analytics/agent controllers (future work)
- WeChat mini-program production domain config
- Agent API key auth
