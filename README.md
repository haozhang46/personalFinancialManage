# Personal Finance Backend

Minimal Spring Boot backend bootstrap for the personal finance platform.

## Local development

Start local infrastructure:

```bash
docker compose up -d
```

Run the application with local settings:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Run the focused bootstrap test:

```bash
./mvnw -q -Dtest=ContextLoadTest test
```
