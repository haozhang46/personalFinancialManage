# Personal Finance Platform

Monorepo: Spring Boot backend + Vue3 admin (`web/`) + uniapp (`miniapp/`) + shared `@pfm/api-client`.

## Backend

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
./mvnw test
```

## Web admin

```bash
pnpm install
pnpm --filter @pfm/web dev
```

## Miniapp

```bash
pnpm --filter @pfm/miniapp dev
```
