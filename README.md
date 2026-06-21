# Personal Finance Platform (Backend)

Spring Boot API for personal finance management. Frontend lives in sibling repo [`personalFinancialManageUI`](../personalFinancialManageUI).

## Local infrastructure

`docker compose up -d` starts **MySQL 8.0** and **Redis 7** for local development.

| Service | Port | JDBC / connection |
|---------|------|-------------------|
| MySQL 8.0 | 3306 | `jdbc:mysql://localhost:3306/pfm?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai` |
| Redis 7 | 6379 | — |

Credentials: user `pfm`, password `pfm`, database `pfm`.

## Run

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
./mvnw test
```

## Migrating data from PostgreSQL

If you have existing data in a PostgreSQL instance, see [docs/mysql-data-migration.md](docs/mysql-data-migration.md) for the pgloader runbook and verification steps.
