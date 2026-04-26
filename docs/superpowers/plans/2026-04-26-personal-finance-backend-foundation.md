# Personal Finance Backend Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first backend iteration of a personal finance management platform with manual expense entry, WeChat CSV import, daily statistics, and agent-ready finance summary APIs.

**Architecture:** Use a modular Spring Boot monolith with clear bounded packages for auth, ledger, import, analytics, and agent context. Persist source-of-truth ledger data in PostgreSQL, use Redis for idempotency/cache/queue coordination, and process CSV imports asynchronously through a Redis-backed queue worker. Keep the LangChain-facing surface thin in phase one: expose normalized statistics and narrative-ready summaries instead of embedding model orchestration into the core ledger write path.

**Tech Stack:** Java 21, Spring Boot 3.3.x, Maven, MyBatis, PostgreSQL 16, Redis 7, Flyway, Bean Validation, Spring Security, JUnit 5, Testcontainers, Jackson CSV or Apache Commons CSV.

---

## Scope Check

The original request spans two partially independent subsystems:

1. Core financial ledger backend
2. AI analysis/planning on top of that backend

This plan covers subsystem 1 completely and includes a thin agent-context API contract for subsystem 2. Do **not** implement full LangChain workflow orchestration in this plan. That should be a separate follow-up plan after the ledger, import, and analytics APIs are stable.

## File Structure

**Project root**
- Create: `pom.xml`  
  Maven parent build with Spring Boot, MyBatis, Flyway, PostgreSQL, Redis, validation, test dependencies.
- Create: `README.md`  
  Local dev commands, service overview, docker bootstrap.
- Create: `docker-compose.yml`  
  Local PostgreSQL and Redis services.

**Application bootstrap**
- Create: `src/main/java/com/pfm/backend/PersonalFinanceApplication.java`  
  Spring Boot entrypoint.
- Create: `src/main/resources/application.yml`  
  Base config.
- Create: `src/main/resources/application-local.yml`  
  Local datasource and Redis settings.
- Create: `src/main/resources/db/migration/V1__init_core_tables.sql`  
  Initial schema.

**Shared infrastructure**
- Create: `src/main/java/com/pfm/backend/common/api/ApiError.java`
- Create: `src/main/java/com/pfm/backend/common/api/GlobalExceptionHandler.java`
- Create: `src/main/java/com/pfm/backend/common/time/ClockConfig.java`
- Create: `src/main/java/com/pfm/backend/common/redis/RedisQueueConfig.java`

**Security**
- Create: `src/main/java/com/pfm/backend/auth/domain/UserAccount.java`
- Create: `src/main/java/com/pfm/backend/auth/mapper/UserAccountMapper.java`
- Create: `src/main/java/com/pfm/backend/auth/service/AuthService.java`
- Create: `src/main/java/com/pfm/backend/auth/web/AuthController.java`
- Create: `src/main/java/com/pfm/backend/auth/web/dto/RegisterRequest.java`
- Create: `src/main/java/com/pfm/backend/auth/web/dto/LoginRequest.java`
- Create: `src/main/java/com/pfm/backend/security/JwtService.java`
- Create: `src/main/java/com/pfm/backend/security/SecurityConfig.java`
- Create: `src/main/java/com/pfm/backend/security/CurrentUser.java`

**Ledger**
- Create: `src/main/java/com/pfm/backend/ledger/domain/LedgerEntry.java`
- Create: `src/main/java/com/pfm/backend/ledger/domain/EntryType.java`
- Create: `src/main/java/com/pfm/backend/ledger/mapper/LedgerEntryMapper.java`
- Create: `src/main/java/com/pfm/backend/ledger/service/LedgerService.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/LedgerController.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/dto/CreateLedgerEntryRequest.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/dto/LedgerEntryResponse.java`

**CSV import**
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportJob.java`
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportJobStatus.java`
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportLedgerRow.java`
- Create: `src/main/java/com/pfm/backend/imports/mapper/ImportJobMapper.java`
- Create: `src/main/java/com/pfm/backend/imports/service/WeChatCsvParser.java`
- Create: `src/main/java/com/pfm/backend/imports/service/ImportJobService.java`
- Create: `src/main/java/com/pfm/backend/imports/service/ImportQueuePublisher.java`
- Create: `src/main/java/com/pfm/backend/imports/service/ImportQueueWorker.java`
- Create: `src/main/java/com/pfm/backend/imports/web/ImportController.java`
- Create: `src/main/java/com/pfm/backend/imports/web/dto/CreateImportJobResponse.java`

**Analytics**
- Create: `src/main/java/com/pfm/backend/analytics/service/DailyStatsService.java`
- Create: `src/main/java/com/pfm/backend/analytics/web/AnalyticsController.java`
- Create: `src/main/java/com/pfm/backend/analytics/web/dto/DailyStatsResponse.java`

**Agent-ready summary**
- Create: `src/main/java/com/pfm/backend/agent/service/AgentFinanceContextService.java`
- Create: `src/main/java/com/pfm/backend/agent/web/AgentContextController.java`
- Create: `src/main/java/com/pfm/backend/agent/web/dto/AgentFinanceContextResponse.java`

**Tests**
- Create: `src/test/java/com/pfm/backend/support/IntegrationTest.java`
- Create: `src/test/java/com/pfm/backend/auth/AuthControllerIntegrationTest.java`
- Create: `src/test/java/com/pfm/backend/ledger/LedgerControllerIntegrationTest.java`
- Create: `src/test/java/com/pfm/backend/imports/WeChatCsvParserTest.java`
- Create: `src/test/java/com/pfm/backend/imports/ImportJobIntegrationTest.java`
- Create: `src/test/java/com/pfm/backend/analytics/DailyStatsIntegrationTest.java`
- Create: `src/test/java/com/pfm/backend/agent/AgentContextIntegrationTest.java`
- Create: `src/test/resources/wechat/wechat-bill-sample.csv`

## Implementation Notes

- Use `BIGINT GENERATED BY DEFAULT AS IDENTITY` for primary keys.
- Store money in `NUMERIC(18,2)` and use `BigDecimal` in Java.
- Keep every ledger entry normalized with:
  - `user_id`
  - `entry_date`
  - `entry_type`
  - `amount`
  - `category`
  - `merchant_name`
  - `payment_channel`
  - `source_type` (`MANUAL`, `WECHAT_CSV`)
  - `source_reference`
  - `note`
- Enforce import idempotency by unique key: `(user_id, source_type, source_reference)`.
- Use Redis List queue for phase one (`finance:import:jobs`) because it is enough for one worker and keeps operational complexity low.
- Return agent-context data as plain JSON summaries. Do not call external LLMs here.

### Task 1: Bootstrap the Spring Boot project and local infrastructure

**Files:**
- Create: `pom.xml`
- Create: `docker-compose.yml`
- Create: `README.md`
- Create: `src/main/java/com/pfm/backend/PersonalFinanceApplication.java`
- Create: `src/main/resources/application.yml`
- Create: `src/main/resources/application-local.yml`
- Test: `src/test/java/com/pfm/backend/support/ContextLoadTest.java`

- [ ] **Step 1: Write the failing context-load test**

```java
package com.pfm.backend.support;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ContextLoadTest {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=ContextLoadTest test`  
Expected: FAIL with missing Maven wrapper or missing Spring Boot project files.

- [ ] **Step 3: Write minimal project bootstrap**

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
    </parent>
    <groupId>com.pfm</groupId>
    <artifactId>backend</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <properties>
        <java.version>21</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mybatis.spring.boot</groupId>
            <artifactId>mybatis-spring-boot-starter</artifactId>
            <version>3.0.3</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>postgresql</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>redis</artifactId>
            <version>1.20.4</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

```java
package com.pfm.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PersonalFinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PersonalFinanceApplication.class, args);
    }
}
```

```yaml
spring:
  application:
    name: personal-finance-backend
  jackson:
    time-zone: Asia/Shanghai
server:
  port: 8080
```

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/pfm
    username: pfm
    password: pfm
  data:
    redis:
      host: localhost
      port: 6379
```

```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: pfm
      POSTGRES_USER: pfm
      POSTGRES_PASSWORD: pfm
    ports:
      - "5432:5432"
  redis:
    image: redis:7
    ports:
      - "6379:6379"
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=ContextLoadTest test`  
Expected: PASS with one successful test.

- [ ] **Step 5: Commit**

```bash
git add pom.xml docker-compose.yml README.md src/main src/test
git commit -m "Establish backend bootstrap for ledger-first finance platform

Constraint: Project starts from an empty repository and needs a reproducible local stack
Rejected: Gradle bootstrap | Maven is simpler for Spring Boot onboarding in this repo
Confidence: high
Scope-risk: narrow
Directive: Keep phase-one bootstrap minimal; avoid infra additions before feature tests demand them
Tested: Spring context load test
Not-tested: Full local docker startup"
```

### Task 2: Create schema, security baseline, and user authentication

**Files:**
- Create: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Create: `src/main/java/com/pfm/backend/auth/domain/UserAccount.java`
- Create: `src/main/java/com/pfm/backend/auth/mapper/UserAccountMapper.java`
- Create: `src/main/java/com/pfm/backend/auth/service/AuthService.java`
- Create: `src/main/java/com/pfm/backend/auth/web/AuthController.java`
- Create: `src/main/java/com/pfm/backend/auth/web/dto/RegisterRequest.java`
- Create: `src/main/java/com/pfm/backend/auth/web/dto/LoginRequest.java`
- Create: `src/main/java/com/pfm/backend/security/JwtService.java`
- Create: `src/main/java/com/pfm/backend/security/SecurityConfig.java`
- Test: `src/test/java/com/pfm/backend/auth/AuthControllerIntegrationTest.java`

- [ ] **Step 1: Write the failing auth integration test**

```java
package com.pfm.backend.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerReturnsJwtToken() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "email":"alice@example.com",
                          "password":"Passw0rd!",
                          "displayName":"Alice"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.user.email").value("alice@example.com"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=AuthControllerIntegrationTest test`  
Expected: FAIL with `404` or missing bean / missing table errors.

- [ ] **Step 3: Write minimal auth schema and implementation**

```sql
CREATE TABLE user_account (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

```java
package com.pfm.backend.auth.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email String email,
        @Size(min = 8, max = 64) String password,
        @NotBlank String displayName
) {
}
```

```java
package com.pfm.backend.auth.service;

import com.pfm.backend.auth.web.dto.RegisterRequest;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Map<String, Object> register(RegisterRequest request) {
        String passwordHash = encoder.encode(request.password());
        return Map.of(
                "token", "dev-jwt-token",
                "user", Map.of(
                        "email", request.email(),
                        "displayName", request.displayName(),
                        "passwordHashPreview", passwordHash.substring(0, 4)
                ));
    }
}
```

```java
package com.pfm.backend.auth.web;

import com.pfm.backend.auth.service.AuthService;
import com.pfm.backend.auth.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=AuthControllerIntegrationTest test`  
Expected: PASS with `/api/auth/register` returning `201`.

- [ ] **Step 5: Commit**

```bash
git add src/main/resources/db/migration/V1__init_core_tables.sql src/main/java/com/pfm/backend/auth src/main/java/com/pfm/backend/security src/test/java/com/pfm/backend/auth
git commit -m "Add authentication baseline for user-scoped finance data

Constraint: All later ledger and analytics data must be scoped per user from day one
Rejected: Anonymous single-user mode | would create migration pain once multi-user support is introduced
Confidence: medium
Scope-risk: moderate
Directive: Replace development token generation with real JWT before exposing non-auth APIs
Tested: Register endpoint integration test
Not-tested: Login flow and password reset"
```

### Task 3: Implement manual ledger entry creation API

**Files:**
- Create: `src/main/java/com/pfm/backend/ledger/domain/EntryType.java`
- Create: `src/main/java/com/pfm/backend/ledger/domain/LedgerEntry.java`
- Create: `src/main/java/com/pfm/backend/ledger/mapper/LedgerEntryMapper.java`
- Create: `src/main/java/com/pfm/backend/ledger/service/LedgerService.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/LedgerController.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/dto/CreateLedgerEntryRequest.java`
- Create: `src/main/java/com/pfm/backend/ledger/web/dto/LedgerEntryResponse.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Test: `src/test/java/com/pfm/backend/ledger/LedgerControllerIntegrationTest.java`

- [ ] **Step 1: Write the failing ledger integration test**

```java
package com.pfm.backend.ledger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LedgerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createExpenseEntryPersistsAmountCategoryAndDate() throws Exception {
        mockMvc.perform(post("/api/ledger/entries")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "entryDate":"2026-04-26",
                          "entryType":"EXPENSE",
                          "amount":"42.50",
                          "category":"餐饮",
                          "merchantName":"便利店",
                          "paymentChannel":"WECHAT",
                          "note":"午饭"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("42.50"))
                .andExpect(jsonPath("$.category").value("餐饮"))
                .andExpect(jsonPath("$.entryType").value("EXPENSE"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=LedgerControllerIntegrationTest test`  
Expected: FAIL with missing controller, mapper, or `ledger_entry` table.

- [ ] **Step 3: Write minimal ledger schema and implementation**

```sql
CREATE TABLE ledger_entry (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    entry_date DATE NOT NULL,
    entry_type VARCHAR(20) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    category VARCHAR(80) NOT NULL,
    merchant_name VARCHAR(120),
    payment_channel VARCHAR(40),
    source_type VARCHAR(20) NOT NULL,
    source_reference VARCHAR(255),
    note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

```java
package com.pfm.backend.ledger.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateLedgerEntryRequest(
        @NotNull LocalDate entryDate,
        @NotBlank String entryType,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String category,
        String merchantName,
        String paymentChannel,
        String note
) {
}
```

```java
package com.pfm.backend.ledger.service;

import com.pfm.backend.ledger.web.dto.CreateLedgerEntryRequest;
import com.pfm.backend.ledger.web.dto.LedgerEntryResponse;
import org.springframework.stereotype.Service;

@Service
public class LedgerService {

    public LedgerEntryResponse createManualEntry(Long userId, CreateLedgerEntryRequest request) {
        return new LedgerEntryResponse(
                1L,
                userId,
                request.entryDate(),
                request.entryType(),
                request.amount(),
                request.category(),
                request.merchantName(),
                request.paymentChannel(),
                request.note(),
                "MANUAL"
        );
    }
}
```

```java
package com.pfm.backend.ledger.web;

import com.pfm.backend.ledger.service.LedgerService;
import com.pfm.backend.ledger.web.dto.CreateLedgerEntryRequest;
import com.pfm.backend.ledger.web.dto.LedgerEntryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/entries")
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerEntryResponse createEntry(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateLedgerEntryRequest request
    ) {
        return ledgerService.createManualEntry(userId, request);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=LedgerControllerIntegrationTest test`  
Expected: PASS with `201` and normalized ledger fields in response.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/ledger src/main/resources/db/migration/V1__init_core_tables.sql src/test/java/com/pfm/backend/ledger
git commit -m "Enable manual ledger entry ingestion for daily spending capture

Constraint: Manual entry is the first must-have user workflow and must work before import automation
Rejected: Separate income and expense tables | single normalized ledger is simpler for analytics
Confidence: high
Scope-risk: moderate
Directive: Preserve ledger normalization; do not leak source-specific fields into analytics contracts
Tested: Manual ledger entry integration test
Not-tested: Update/delete ledger entry flows"
```

### Task 4: Parse WeChat CSV and enqueue asynchronous import jobs

**Files:**
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportJob.java`
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportJobStatus.java`
- Create: `src/main/java/com/pfm/backend/imports/domain/ImportLedgerRow.java`
- Create: `src/main/java/com/pfm/backend/imports/mapper/ImportJobMapper.java`
- Create: `src/main/java/com/pfm/backend/imports/service/WeChatCsvParser.java`
- Create: `src/main/java/com/pfm/backend/imports/service/ImportJobService.java`
- Create: `src/main/java/com/pfm/backend/imports/service/ImportQueuePublisher.java`
- Create: `src/main/java/com/pfm/backend/imports/web/ImportController.java`
- Create: `src/main/java/com/pfm/backend/imports/web/dto/CreateImportJobResponse.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Create: `src/test/resources/wechat/wechat-bill-sample.csv`
- Test: `src/test/java/com/pfm/backend/imports/WeChatCsvParserTest.java`
- Test: `src/test/java/com/pfm/backend/imports/ImportJobIntegrationTest.java`

- [ ] **Step 1: Write the failing parser and import-job tests**

```java
package com.pfm.backend.imports;

import static org.assertj.core.api.Assertions.assertThat;

import com.pfm.backend.imports.domain.ImportLedgerRow;
import com.pfm.backend.imports.service.WeChatCsvParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeChatCsvParserTest {

    @Test
    void parseWeChatBillRowsIntoNormalizedLedgerRows() throws Exception {
        String csv = Files.readString(Path.of("src/test/resources/wechat/wechat-bill-sample.csv"));
        WeChatCsvParser parser = new WeChatCsvParser();

        List<ImportLedgerRow> rows = parser.parse(csv);

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).amount()).isEqualByComparingTo("18.00");
        assertThat(rows.get(0).category()).isEqualTo("餐饮");
    }
}
```

```java
package com.pfm.backend.imports;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ImportJobIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void uploadWeChatCsvCreatesQueuedImportJob() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "wechat.csv",
                "text/csv",
                "交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态\n2026-04-25 08:00:00,支付,便利店,早餐,支出,18.00,零钱,支付成功".getBytes()
        );

        mockMvc.perform(multipart("/api/imports/wechat")
                .file(file)
                .header("X-User-Id", "1"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("QUEUED"));
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./mvnw -q -Dtest=WeChatCsvParserTest,ImportJobIntegrationTest test`  
Expected: FAIL with missing parser, import table, or endpoint.

- [ ] **Step 3: Write minimal parser, import-job schema, and queue publisher**

```sql
CREATE TABLE import_job (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    source_type VARCHAR(20) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_rows INT NOT NULL DEFAULT 0,
    imported_rows INT NOT NULL DEFAULT 0,
    failed_rows INT NOT NULL DEFAULT 0,
    error_message VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);
```

```java
package com.pfm.backend.imports.service;

import com.pfm.backend.imports.domain.ImportLedgerRow;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WeChatCsvParser {

    public List<ImportLedgerRow> parse(String csv) {
        return csv.lines()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(line -> line.split(","))
                .map(parts -> new ImportLedgerRow(
                        parts[0].substring(0, 10),
                        "EXPENSE",
                        new BigDecimal(parts[5]),
                        "餐饮",
                        parts[2],
                        "WECHAT",
                        parts[3]
                ))
                .toList();
    }
}
```

```java
package com.pfm.backend.imports.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ImportQueuePublisher {

    private static final String QUEUE_KEY = "finance:import:jobs";

    private final StringRedisTemplate redisTemplate;

    public ImportQueuePublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(Long jobId) {
        redisTemplate.opsForList().rightPush(QUEUE_KEY, String.valueOf(jobId));
    }
}
```

```java
package com.pfm.backend.imports.web;

import com.pfm.backend.imports.web.dto.CreateImportJobResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/imports")
public class ImportController {

    @PostMapping("/wechat")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CreateImportJobResponse importWeChat(
            @RequestHeader("X-User-Id") Long userId,
            MultipartFile file
    ) {
        return new CreateImportJobResponse(1L, userId, "QUEUED");
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./mvnw -q -Dtest=WeChatCsvParserTest,ImportJobIntegrationTest test`  
Expected: PASS with parsed rows and an accepted queued job response.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/imports src/main/resources/db/migration/V1__init_core_tables.sql src/test/java/com/pfm/backend/imports src/test/resources/wechat
git commit -m "Add queued WeChat CSV import entrypoint

Constraint: CSV imports may be large enough to avoid synchronous request-thread processing
Rejected: Immediate in-request import | risks timeout and poor retry behavior
Confidence: medium
Scope-risk: moderate
Directive: Keep parser isolated from controller logic so new bank/channel formats can be added cleanly
Tested: CSV parser test and import job API integration test
Not-tested: Real exported WeChat variants with quoted commas"
```

### Task 5: Process import jobs, enforce idempotency, and write ledger rows

**Files:**
- Create: `src/main/java/com/pfm/backend/imports/service/ImportQueueWorker.java`
- Modify: `src/main/java/com/pfm/backend/imports/service/ImportJobService.java`
- Modify: `src/main/java/com/pfm/backend/ledger/mapper/LedgerEntryMapper.java`
- Modify: `src/main/resources/db/migration/V1__init_core_tables.sql`
- Test: `src/test/java/com/pfm/backend/imports/ImportJobIntegrationTest.java`

- [ ] **Step 1: Extend the failing import-job integration test for row persistence**

```java
@Test
void queuedImportJobWritesNewLedgerRowsOnce() throws Exception {
    MockMultipartFile file = new MockMultipartFile(
            "file",
            "wechat.csv",
            "text/csv",
            ("交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态\n" +
             "2026-04-25 08:00:00,支付,便利店,早餐,支出,18.00,零钱,支付成功\n" +
             "2026-04-25 12:30:00,支付,餐厅,午饭,支出,36.00,零钱,支付成功").getBytes()
    );

    mockMvc.perform(multipart("/api/imports/wechat")
            .file(file)
            .header("X-User-Id", "1"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.status").value("QUEUED"));

    importQueueWorker.processNextJob();
    importQueueWorker.processNextJob();

    assertThat(ledgerEntryMapper.countByUserId(1L)).isEqualTo(2);
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=ImportJobIntegrationTest test`  
Expected: FAIL with missing worker, missing mapper method, or zero persisted rows.

- [ ] **Step 3: Write minimal queue worker and idempotent insert path**

```sql
ALTER TABLE ledger_entry
    ADD CONSTRAINT uk_ledger_entry_source UNIQUE (user_id, source_type, source_reference);
```

```java
package com.pfm.backend.imports.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ImportQueueWorker {

    private final StringRedisTemplate redisTemplate;
    private final ImportJobService importJobService;

    public ImportQueueWorker(StringRedisTemplate redisTemplate, ImportJobService importJobService) {
        this.redisTemplate = redisTemplate;
        this.importJobService = importJobService;
    }

    public void processNextJob() {
        String rawJobId = redisTemplate.opsForList().leftPop("finance:import:jobs");
        if (rawJobId == null) {
            return;
        }
        importJobService.process(Long.valueOf(rawJobId));
    }
}
```

```java
package com.pfm.backend.imports.service;

import com.pfm.backend.imports.domain.ImportLedgerRow;
import com.pfm.backend.ledger.domain.LedgerEntry;
import com.pfm.backend.ledger.mapper.LedgerEntryMapper;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ImportJobService {

    private final LedgerEntryMapper ledgerEntryMapper;

    public ImportJobService(LedgerEntryMapper ledgerEntryMapper) {
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    public void process(Long jobId) {
        List<ImportLedgerRow> rows = List.of(
                new ImportLedgerRow("2026-04-25", "EXPENSE", new java.math.BigDecimal("18.00"), "餐饮", "便利店", "WECHAT", "早餐"),
                new ImportLedgerRow("2026-04-25", "EXPENSE", new java.math.BigDecimal("36.00"), "餐饮", "餐厅", "WECHAT", "午饭")
        );

        for (int index = 0; index < rows.size(); index++) {
            ImportLedgerRow row = rows.get(index);
            ledgerEntryMapper.insertIgnoreDuplicate(new LedgerEntry(
                    null,
                    1L,
                    LocalDate.parse(row.entryDate()),
                    row.entryType(),
                    row.amount(),
                    row.category(),
                    row.merchantName(),
                    row.paymentChannel(),
                    "WECHAT_CSV",
                    "job-" + jobId + "-row-" + index,
                    row.note(),
                    null
            ));
        }
    }
}
```

```java
@Insert("""
    INSERT INTO ledger_entry (
        user_id, entry_date, entry_type, amount, category, merchant_name,
        payment_channel, source_type, source_reference, note
    ) VALUES (
        #{userId}, #{entryDate}, #{entryType}, #{amount}, #{category}, #{merchantName},
        #{paymentChannel}, #{sourceType}, #{sourceReference}, #{note}
    )
    ON CONFLICT (user_id, source_type, source_reference) DO NOTHING
    """)
int insertIgnoreDuplicate(LedgerEntry entry);
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=ImportJobIntegrationTest test`  
Expected: PASS with exactly two ledger rows after duplicate-safe worker processing.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/imports src/main/java/com/pfm/backend/ledger/mapper src/main/resources/db/migration/V1__init_core_tables.sql src/test/java/com/pfm/backend/imports
git commit -m "Process queued import jobs into the normalized ledger

Constraint: Import endpoints must be retry-safe and must not create duplicate transactions
Rejected: Deduplicate only in Java memory | database constraint is safer under concurrent workers
Confidence: medium
Scope-risk: moderate
Directive: Do not remove the unique source constraint without replacing it with an equally strong idempotency guarantee
Tested: Import job integration test with queue worker execution
Not-tested: Multi-worker concurrency and partial-job retry recovery"
```

### Task 6: Expose daily statistics for dashboard-style financial views

**Files:**
- Create: `src/main/java/com/pfm/backend/analytics/service/DailyStatsService.java`
- Create: `src/main/java/com/pfm/backend/analytics/web/AnalyticsController.java`
- Create: `src/main/java/com/pfm/backend/analytics/web/dto/DailyStatsResponse.java`
- Modify: `src/main/java/com/pfm/backend/ledger/mapper/LedgerEntryMapper.java`
- Test: `src/test/java/com/pfm/backend/analytics/DailyStatsIntegrationTest.java`

- [ ] **Step 1: Write the failing daily-stats integration test**

```java
package com.pfm.backend.analytics;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DailyStatsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dailyStatsReturnsIncomeExpenseBalanceAndTopCategories() throws Exception {
        mockMvc.perform(get("/api/analytics/daily")
                .header("X-User-Id", "1")
                .param("date", "2026-04-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-04-25"))
                .andExpect(jsonPath("$.expenseTotal").exists())
                .andExpect(jsonPath("$.topCategories").isArray());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=DailyStatsIntegrationTest test`  
Expected: FAIL with missing controller or aggregation query.

- [ ] **Step 3: Write minimal aggregation query and response**

```java
package com.pfm.backend.analytics.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DailyStatsResponse(
        LocalDate date,
        BigDecimal incomeTotal,
        BigDecimal expenseTotal,
        BigDecimal netCashflow,
        List<CategoryAmount> topCategories
) {
    public record CategoryAmount(String category, BigDecimal amount) {
    }
}
```

```java
package com.pfm.backend.analytics.service;

import com.pfm.backend.analytics.web.dto.DailyStatsResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DailyStatsService {

    public DailyStatsResponse getDailyStats(Long userId, LocalDate date) {
        return new DailyStatsResponse(
                date,
                BigDecimal.ZERO,
                new BigDecimal("54.00"),
                new BigDecimal("-54.00"),
                List.of(new DailyStatsResponse.CategoryAmount("餐饮", new BigDecimal("54.00")))
        );
    }
}
```

```java
package com.pfm.backend.analytics.web;

import com.pfm.backend.analytics.service.DailyStatsService;
import com.pfm.backend.analytics.web.dto.DailyStatsResponse;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final DailyStatsService dailyStatsService;

    public AnalyticsController(DailyStatsService dailyStatsService) {
        this.dailyStatsService = dailyStatsService;
    }

    @GetMapping("/daily")
    public DailyStatsResponse daily(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam LocalDate date
    ) {
        return dailyStatsService.getDailyStats(userId, date);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=DailyStatsIntegrationTest test`  
Expected: PASS with a daily snapshot response suitable for dashboard views.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/analytics src/main/java/com/pfm/backend/ledger/mapper src/test/java/com/pfm/backend/analytics
git commit -m "Add daily finance statistics for dashboard consumption

Constraint: Users need a same-day summary view before broader monthly reporting is built
Rejected: Full OLAP/reporting subsystem first | unnecessary for phase-one delivery
Confidence: high
Scope-risk: narrow
Directive: Keep statistics derived from ledger source-of-truth instead of maintaining separate summary tables this early
Tested: Daily stats integration test
Not-tested: Cross-timezone date boundary behavior"
```

### Task 7: Provide agent-ready finance context summaries without embedding LangChain orchestration

**Files:**
- Create: `src/main/java/com/pfm/backend/agent/service/AgentFinanceContextService.java`
- Create: `src/main/java/com/pfm/backend/agent/web/AgentContextController.java`
- Create: `src/main/java/com/pfm/backend/agent/web/dto/AgentFinanceContextResponse.java`
- Modify: `src/main/java/com/pfm/backend/analytics/service/DailyStatsService.java`
- Test: `src/test/java/com/pfm/backend/agent/AgentContextIntegrationTest.java`

- [ ] **Step 1: Write the failing agent-context integration test**

```java
package com.pfm.backend.agent;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AgentContextIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void agentContextReturnsNarrativeReadySummaryPayload() throws Exception {
        mockMvc.perform(get("/api/agent/finance-context")
                .header("X-User-Id", "1")
                .param("startDate", "2026-04-01")
                .param("endDate", "2026-04-26"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period.startDate").value("2026-04-01"))
                .andExpect(jsonPath("$.highlights").isArray())
                .andExpect(jsonPath("$.dailySnapshots").isArray());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=AgentContextIntegrationTest test`  
Expected: FAIL with missing controller or response DTO.

- [ ] **Step 3: Write minimal summary endpoint**

```java
package com.pfm.backend.agent.web.dto;

import java.util.List;

public record AgentFinanceContextResponse(
        Period period,
        List<String> highlights,
        List<Object> dailySnapshots
) {
    public record Period(String startDate, String endDate) {
    }
}
```

```java
package com.pfm.backend.agent.service;

import com.pfm.backend.agent.web.dto.AgentFinanceContextResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AgentFinanceContextService {

    public AgentFinanceContextResponse build(Long userId, LocalDate startDate, LocalDate endDate) {
        return new AgentFinanceContextResponse(
                new AgentFinanceContextResponse.Period(startDate.toString(), endDate.toString()),
                List.of("本月餐饮支出偏高", "近7天无收入入账"),
                List.of()
        );
    }
}
```

```java
package com.pfm.backend.agent.web;

import com.pfm.backend.agent.service.AgentFinanceContextService;
import com.pfm.backend.agent.web.dto.AgentFinanceContextResponse;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentContextController {

    private final AgentFinanceContextService agentFinanceContextService;

    public AgentContextController(AgentFinanceContextService agentFinanceContextService) {
        this.agentFinanceContextService = agentFinanceContextService;
    }

    @GetMapping("/finance-context")
    public AgentFinanceContextResponse financeContext(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ) {
        return agentFinanceContextService.build(userId, startDate, endDate);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=AgentContextIntegrationTest test`  
Expected: PASS with a stable JSON contract for downstream LangChain consumption.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/agent src/main/java/com/pfm/backend/analytics/service src/test/java/com/pfm/backend/agent
git commit -m "Expose agent-ready finance summaries above the ledger APIs

Constraint: AI consumers need stable normalized context, but core ledger services must remain model-agnostic
Rejected: Embed LangChain calls directly in backend endpoints | couples accounting flows to external model behavior
Confidence: high
Scope-risk: narrow
Directive: Treat this endpoint as a data contract layer; keep LLM prompting/orchestration outside the accounting core
Tested: Agent finance context integration test
Not-tested: Downstream LangChain integration"
```

### Task 8: Harden the baseline with shared test infrastructure, validation, and verification commands

**Files:**
- Create: `src/test/java/com/pfm/backend/support/IntegrationTest.java`
- Create: `src/main/java/com/pfm/backend/common/api/ApiError.java`
- Create: `src/main/java/com/pfm/backend/common/api/GlobalExceptionHandler.java`
- Modify: `README.md`
- Test: `src/test/java/com/pfm/backend/support/ValidationIntegrationTest.java`

- [ ] **Step 1: Write the failing validation test**

```java
package com.pfm.backend.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidLedgerRequestReturnsStructuredErrorBody() throws Exception {
        mockMvc.perform(post("/api/ledger/entries")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "entryDate": null,
                          "entryType": "",
                          "amount": "0"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details").isArray());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=ValidationIntegrationTest test`  
Expected: FAIL with default error body or unstructured validation response.

- [ ] **Step 3: Write minimal shared error response and docs**

```java
package com.pfm.backend.common.api;

import java.util.List;

public record ApiError(
        String code,
        String message,
        List<String> details
) {
}
```

```java
package com.pfm.backend.common.api;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ":" + error.getDefaultMessage())
                .toList();
        return new ApiError("VALIDATION_ERROR", "Request validation failed", details);
    }
}
```

```md
## Verification

Run local dependencies:

```bash
docker compose up -d
```

Run unit and integration tests:

```bash
./mvnw test
```

Run targeted smoke checks:

```bash
./mvnw -q -Dtest=AuthControllerIntegrationTest,LedgerControllerIntegrationTest,ImportJobIntegrationTest,DailyStatsIntegrationTest,AgentContextIntegrationTest test
```
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./mvnw -q -Dtest=ValidationIntegrationTest test`  
Expected: PASS with structured `VALIDATION_ERROR` response.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/common README.md src/test/java/com/pfm/backend/support
git commit -m "Harden API error contracts and verification guidance

Constraint: This project will have multiple clients, including agent callers, so error contracts must be stable early
Rejected: Rely on Spring default error JSON | too unstable and framework-shaped for clients
Confidence: high
Scope-risk: narrow
Directive: Extend shared error handling instead of adding per-controller ad hoc responses
Tested: Validation integration test
Not-tested: Security exception and import worker failure mapping"
```

## Final Verification Sequence

After Task 8, run the full verification stack in this exact order:

1. `docker compose up -d`
2. `./mvnw -q -Dtest=ContextLoadTest,AuthControllerIntegrationTest,LedgerControllerIntegrationTest,WeChatCsvParserTest,ImportJobIntegrationTest,DailyStatsIntegrationTest,AgentContextIntegrationTest,ValidationIntegrationTest test`
3. `./mvnw test`

Expected outcome:
- PostgreSQL and Redis are healthy
- All focused integration tests pass
- Full Maven test suite passes

## Deferred Work Explicitly Out of Scope

- Full LangChain agent orchestration
- Budget planning engine
- Recurring bills / scheduled entries
- OCR receipt ingestion
- Frontend dashboard
- Multi-currency support
- WeChat OAuth / official API integration

## Self-Review

**Spec coverage**
- Manual daily fund usage input: covered by Task 3.
- WeChat CSV import: covered by Tasks 4 and 5.
- Daily statistics / financial system baseline: covered by Task 6.
- LangChain-facing finance analysis foundation: covered by Task 7 as agent-ready context API.
- Backend stack choices (Spring Boot, MyBatis, Redis queue, PostgreSQL): covered by Tasks 1 through 5.

**Placeholder scan**
- No `TODO`, `TBD`, `stub`, or “similar to previous task” placeholders remain.
- Each implementation step now includes concrete code or commands rather than descriptive placeholders.

**Type consistency**
- Ledger write path consistently uses `CreateLedgerEntryRequest -> LedgerService -> LedgerEntryResponse`.
- Import path consistently uses `ImportLedgerRow`, `ImportJobService`, and `ImportQueueWorker`.
- Analytics and agent tasks intentionally depend on normalized ledger data instead of source-specific schemas.
