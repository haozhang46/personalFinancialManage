# MySQL 8.0 Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Switch backend from PostgreSQL 16 to MySQL 8.0 with rewritten Flyway V1, fixed mapper SQL, updated deps/config, and pgloader migration runbook.

**Architecture:** Single-database cutover. Rewrite V1 migration in MySQL syntax; replace JDBC/Flyway/docker deps; fix one Postgres-specific query in BudgetMapper; H2 tests use MODE=MySQL.

**Tech Stack:** Java 21, Spring Boot 3.3.5, MyBatis, MySQL 8.0, Flyway, mysql-connector-j, pgloader

**Spec:** `docs/superpowers/specs/2026-06-21-mysql-migration-design.md`

---

### Task 1: Dependencies and runtime configuration

**Files:**
- Modify: `pom.xml`
- Modify: `docker-compose.yml`
- Modify: `src/main/resources/application-local.yml`

- [ ] Replace `flyway-database-postgresql` + `postgresql` with `flyway-database-mysql` + `com.mysql:mysql-connector-j`
- [ ] Replace `testcontainers postgresql` with `testcontainers mysql`
- [ ] docker-compose: mysql:8.0 service (remove postgres)
- [ ] application-local.yml JDBC URL for MySQL 8

Run: `./mvnw -q test` (may fail until Task 2)

---

### Task 2: Flyway V1 MySQL schema and BudgetMapper

**Files:**
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Modify: `src/main/java/com/pfm/backend/budget/mapper/BudgetMapper.java`
- Modify: `src/test/resources/application.yml` — H2 `MODE=MySQL`

MySQL V1 must use AUTO_INCREMENT, DECIMAL(18,2), backticks on `year_month`, InnoDB, utf8mb4.

BudgetMapper:
```java
DATE_FORMAT(entry_date, '%Y-%m') = #{yearMonth}
```

Run: `./mvnw test` — ALL PASS

---

### Task 3: Documentation and data migration runbook

**Files:**
- Modify: `README.md`
- Modify: `CLAUDE.md`
- Create: `docs/mysql-data-migration.md`

Document pgloader command and verification steps.

---

### Task 4: Commit on feature branch

Commit with message describing MySQL cutover. Do not push unless asked.
