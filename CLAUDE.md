# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.


> **Note:** Frontend code lives in the sibling repo `personalFinancialManageUI`; this repository is backend-only.
## Commands

```bash
# Start local infrastructure (MySQL 8.0, Redis 7)
docker compose up -d

# Run the application with local profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Run all tests
./mvnw test

# Run a single test class
./mvnw -q -Dtest=ClassName test

# Run multiple specific tests
./mvnw -q -Dtest=TestA,TestB test
```

Maven stores dependencies in `.m2/repository` (configured via `.mvn/maven.config`).

## Architecture

**Stack:** Java 21, Spring Boot 3.3.5, MyBatis 3.0.3, MySQL 8.0, Redis 7, Flyway, JUnit 5 + Testcontainers.

**Package layout** (under `com.pfm.backend`):
- `auth` — user registration/login, password hashing
- `ledger` — source-of-truth normalized transaction entries
- `imports` — WeChat CSV parsing, async import jobs via Redis List queue (`finance:import:jobs`)
- `analytics` — daily stats aggregated from ledger data
- `agent` — thin JSON contract layer for downstream AI consumers (no LangChain orchestration here)
- `common` — shared error responses (`ApiError`), global exception handler
- `security` — JWT, `SecurityConfig`, `CurrentUser`

**Key design rules:**
- Money is always `BigDecimal` in Java, `DECIMAL(18,2)` in MySQL.
- Every ledger entry is user-scoped. Dev APIs use `X-User-Id` header; real JWT auth is planned.
- Import idempotency is enforced by a unique constraint on `(user_id, source_type, source_reference)`.
- CSV imports are processed asynchronously — the controller accepts the file and enqueues a job; a worker pops from Redis and writes rows.
- The agent context API returns narrative-ready summaries. Keep LLM prompting/orchestration outside the accounting core.
- Primary keys use `BIGINT NOT NULL AUTO_INCREMENT`.
- Timezone is `Asia/Shanghai`. Server runs on port 8080.

**Current state:** Bootstrap phase complete (context-load test passes). Feature implementation follows the 8-task plan in `docs/superpowers/plans/2026-04-26-personal-finance-backend-foundation.md`.
