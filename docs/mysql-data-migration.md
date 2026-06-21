# PostgreSQL → MySQL Data Migration

One-time migration of existing PostgreSQL data into the MySQL 8.0 schema used by this project.

## Prerequisites

1. **PostgreSQL source** — still running with your existing data (e.g. `postgresql://pfm:pfm@localhost:5432/pfm`).
2. **MySQL target** — running via `docker compose up -d` with an **empty** schema already created:
   - Run the app once (`./mvnw spring-boot:run -Dspring-boot.run.profiles=local`), or
   - Run `./mvnw flyway:migrate` against the local MySQL instance.

Do **not** migrate `flyway_schema_history` from PostgreSQL. Flyway creates a fresh history table on MySQL when V1 runs.

## Install pgloader

```bash
brew install pgloader
```

## Run pgloader

```bash
pgloader postgresql://pfm:pfm@localhost:5432/pfm mysql://pfm:pfm@localhost:3306/pfm
```

pgloader copies application tables from Postgres into the existing MySQL schema. Ensure MySQL tables exist (Flyway) before running.

## Verification

1. **Row counts** — compare `COUNT(*)` per table on both databases:

   ```bash
   # PostgreSQL
   psql postgresql://pfm:pfm@localhost:5432/pfm -c "SELECT 'users' AS t, COUNT(*) FROM users; ..."

   # MySQL
   mysql -u pfm -ppfm pfm -e "SELECT 'users' AS t, COUNT(*) FROM users; ..."
   ```

   Check at least: `users`, `categories`, `ledger_entries`, `import_jobs`, `budgets`, `daily_stats`.

2. **Smoke test** — start the app against MySQL and verify:
   - Register or login with an existing user
   - List categories and ledger entries for that user

## Fallback (small datasets)

For small tables or when pgloader is unavailable:

1. Export CSV from PostgreSQL:

   ```bash
   psql postgresql://pfm:pfm@localhost:5432/pfm -c "\COPY users TO '/tmp/users.csv' CSV HEADER"
   ```

2. Import into MySQL (disable foreign key checks if needed):

   ```bash
   mysql -u pfm -ppfm pfm -e "SET FOREIGN_KEY_CHECKS=0; LOAD DATA LOCAL INFILE '/tmp/users.csv' INTO TABLE users FIELDS TERMINATED BY ',' ENCLOSED BY '\"' LINES TERMINATED BY '\n' IGNORE 1 ROWS; SET FOREIGN_KEY_CHECKS=1;"
   ```

Repeat per table in dependency order (e.g. `users` → `categories` → `ledger_entries`).

## Notes

- `flyway_schema_history` is **MySQL-only** after cutover; do not copy or migrate it from PostgreSQL.
- After migration, remove or stop the PostgreSQL service if it is no longer needed.
