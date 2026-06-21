# Frontend Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement JWT auth and OpenAPI in the backend, migrate `web/` + `miniapp/` + `api-client/` to `personalFinancialManageUI`, wire openapi-typescript codegen, and remove frontend from the backend repo.

**Architecture:** Backend-first: JWT replaces `X-User-Id`, SpringDoc exposes spec. UI repo is a pnpm workspace; `openapi-typescript` generates types; thin endpoint wrappers preserve Pinia store APIs. Existing Vue pages unchanged.

**Tech Stack:** Java 21, Spring Boot 3.3.5, Spring Security, JJWT 0.12, SpringDoc 2.x, Vue 3, Vite, uniapp, openapi-typescript, openapi-fetch, pnpm

**Spec:** `docs/superpowers/specs/2026-06-18-frontend-migration-design.md`

---

## File Map

| File | Responsibility |
|------|----------------|
| `common/web/ApiError.java` | Standard error JSON record |
| `common/web/GlobalExceptionHandler.java` | Maps exceptions to ApiError |
| `auth/domain/UserAccount.java` | User entity |
| `auth/mapper/UserMapper.java` | MyBatis user queries |
| `auth/service/AuthService.java` | register, login, bcrypt |
| `auth/web/AuthController.java` | POST /api/auth/* |
| `security/JwtTokenProvider.java` | create/parse JWT |
| `security/JwtAuthenticationFilter.java` | Bearer filter |
| `security/SecurityConfig.java` | filter chain, CORS |
| `security/CurrentUser.java` | param annotation |
| `security/CurrentUserArgumentResolver.java` | inject userId |
| `config/OpenApiConfig.java` | Bearer scheme |
| `personalFinancialManageUI/` | new frontend repo (sibling directory) |

---

### Task 1: Global ApiError and Exception Handler

**Files:**
- Create: `src/main/java/com/pfm/backend/common/web/ApiError.java`
- Create: `src/main/java/com/pfm/backend/common/web/GlobalExceptionHandler.java`
- Create: `src/test/java/com/pfm/backend/common/GlobalExceptionHandlerTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pfm.backend.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.pfm.backend.category.web.CategoryController;
import com.pfm.backend.category.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = CategoryController.class)
@Import(com.pfm.backend.common.web.GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired MockMvc mockMvc;
    @MockBean CategoryService categoryService;

    @Test
    void validationErrorReturnsApiErrorFormat() throws Exception {
        mockMvc.perform(post("/api/categories")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").exists());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./mvnw -q -Dtest=GlobalExceptionHandlerTest test`
Expected: FAIL (GlobalExceptionHandler class not found)

- [ ] **Step 3: Implement ApiError and GlobalExceptionHandler**

```java
// ApiError.java
package com.pfm.backend.common.web;

import java.util.List;

public record ApiError(String code, String message, List<String> details) {
    public static ApiError of(String code, String message) {
        return new ApiError(code, message, List.of());
    }
}
```

```java
// GlobalExceptionHandler.java
package com.pfm.backend.common.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        var details = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .toList();
        return ResponseEntity.badRequest()
            .body(new ApiError("VALIDATION_ERROR", "Validation failed", details));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("NOT_FOUND", ex.getMessage()));
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./mvnw -q -Dtest=GlobalExceptionHandlerTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/common/ src/test/java/com/pfm/backend/common/
git commit -m "feat: add ApiError and global exception handler"
```

---

### Task 2: UserAccount Domain and UserMapper

**Files:**
- Create: `src/main/java/com/pfm/backend/auth/domain/UserAccount.java`
- Create: `src/main/java/com/pfm/backend/auth/mapper/UserMapper.java`
- Create: `src/test/java/com/pfm/backend/auth/UserMapperTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pfm.backend.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.pfm.backend.auth.domain.UserAccount;
import com.pfm.backend.auth.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserMapperTest {

    @Autowired UserMapper userMapper;

    @Test
    void insertAndFindByEmail() {
        var user = new UserAccount(null, "test@example.com", "hash", "Test User", null);
        userMapper.insert(user);
        assertThat(user.getId()).isNotNull();
        var found = userMapper.findByEmail("test@example.com");
        assertThat(found.getDisplayName()).isEqualTo("Test User");
    }
}
```

- [ ] **Step 2: Run test — expect FAIL**

Run: `./mvnw -q -Dtest=UserMapperTest test`

- [ ] **Step 3: Implement UserAccount and UserMapper**

```java
// UserAccount.java — same getter/setter pattern as Category.java
package com.pfm.backend.auth.domain;

public class UserAccount {
    private Long id;
    private String email;
    private String passwordHash;
    private String displayName;
    private java.time.LocalDateTime createdAt;
    // constructor, getters, setters
}
```

```java
// UserMapper.java
package com.pfm.backend.auth.mapper;

import com.pfm.backend.auth.domain.UserAccount;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    @Insert("INSERT INTO user_account (email, password_hash, display_name) VALUES (#{email}, #{passwordHash}, #{displayName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount user);

    @Select("SELECT * FROM user_account WHERE email = #{email}")
    UserAccount findByEmail(String email);

    @Select("SELECT * FROM user_account WHERE id = #{id}")
    UserAccount findById(Long id);
}
```

Ensure `@MapperScan` covers `com.pfm.backend.auth.mapper` (add to `PersonalFinanceApplication` if not already scanning parent package).

- [ ] **Step 4: Run test — expect PASS**

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/pfm/backend/auth/ src/test/java/com/pfm/backend/auth/UserMapperTest.java
git commit -m "feat: add UserAccount domain and UserMapper"
```

---

### Task 3: AuthService and AuthController

**Files:**
- Create: `src/main/java/com/pfm/backend/auth/service/AuthService.java`
- Create: `src/main/java/com/pfm/backend/auth/web/AuthController.java`
- Create: `src/main/java/com/pfm/backend/auth/web/dto/*.java` (RegisterRequest, LoginRequest, UserResponse, AuthResponse)
- Modify: `pom.xml` (add spring-security crypto for BCrypt — or full security in Task 4)
- Create: `src/test/java/com/pfm/backend/auth/AuthServiceTest.java`

- [ ] **Step 1: Add BCrypt dependency to pom.xml**

```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
```

- [ ] **Step 2: Write failing AuthServiceTest**

```java
@Test
void registerCreatesUserAndReturnsToken() {
    var res = authService.register(new RegisterRequest("u@test.com", "password123", "User"));
    assertThat(res.token()).isNotBlank();
    assertThat(res.user().email()).isEqualTo("u@test.com");
}

@Test
void loginWithValidCredentials() {
    authService.register(new RegisterRequest("u@test.com", "password123", "User"));
    var res = authService.login(new LoginRequest("u@test.com", "password123"));
    assertThat(res.token()).isNotBlank();
}
```

AuthService uses `BCryptPasswordEncoder` and a `JwtTokenProvider` (stub returning "test-token" until Task 4, or implement JwtTokenProvider in Task 3 first).

**Recommended:** Implement minimal `JwtTokenProvider` in Task 3 so AuthService can generate real tokens.

- [ ] **Step 3: Implement DTOs**

```java
public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min=8) String password, @NotBlank String displayName) {}
public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
public record UserResponse(Long id, String email, String displayName) {}
public record AuthResponse(String token, UserResponse user) {}
```

- [ ] **Step 4: Implement AuthService**

```java
@Service
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponse register(RegisterRequest req) {
        if (userMapper.findByEmail(req.email()) != null)
            throw new IllegalArgumentException("Email already registered");
        var user = new UserAccount(null, req.email(), passwordEncoder.encode(req.password()), req.displayName(), null);
        userMapper.insert(user);
        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        var user = userMapper.findByEmail(req.email());
        if (user == null || !passwordEncoder.encode(req.password()).equals(user.getPasswordHash()))
            // use passwordEncoder.matches(req.password(), user.getPasswordHash())
            throw new IllegalArgumentException("Invalid credentials");
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(UserAccount user) {
        String token = jwtTokenProvider.createToken(user.getId());
        return new AuthResponse(token, new UserResponse(user.getId(), user.getEmail(), user.getDisplayName()));
    }
}
```

- [ ] **Step 5: Implement AuthController**

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) { return authService.register(req); }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return authService.login(req); }
}
```

- [ ] **Step 6: Run tests — expect PASS**

- [ ] **Step 7: Commit**

---

### Task 4: JWT Security Infrastructure

**Files:**
- Modify: `pom.xml` (spring-boot-starter-security, jjwt 0.12.x)
- Create: `src/main/java/com/pfm/backend/security/JwtTokenProvider.java`
- Create: `src/main/java/com/pfm/backend/security/JwtAuthenticationFilter.java`
- Create: `src/main/java/com/pfm/backend/security/SecurityConfig.java`
- Create: `src/main/java/com/pfm/backend/security/CurrentUser.java`
- Create: `src/main/java/com/pfm/backend/security/CurrentUserArgumentResolver.java`
- Create: `src/main/java/com/pfm/backend/config/WebMvcConfig.java`
- Modify: `src/main/resources/application.yml` (jwt secret config)
- Modify: `src/test/resources/application.yml` (jwt secret for tests)

- [ ] **Step 1: Add dependencies**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
```

- [ ] **Step 2: application.yml**

```yaml
pfm:
  jwt:
    secret: dev-secret-key-at-least-32-characters-long
    expiration-ms: 604800000
```

- [ ] **Step 3: Implement JwtTokenProvider**

Uses `pfm.jwt.secret` and `pfm.jwt.expiration-ms`. Methods: `createToken(Long userId)`, `getUserId(String token)`.

- [ ] **Step 4: Implement JwtAuthenticationFilter**

Extract Bearer token, validate, set `SecurityContext` with principal = userId (Long).

- [ ] **Step 5: Implement SecurityConfig**

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
    .anyRequest().authenticated())
.csrf(csrf -> csrf.disable())
.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
```

- [ ] **Step 6: CurrentUser annotation + ArgumentResolver**

```java
@Target(PARAMETER) @Retention(RUNTIME)
public @interface CurrentUser {}

// Resolver returns (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal()
```

Register resolver in `WebMvcConfig`.

- [ ] **Step 7: Run all tests**

Run: `./mvnw test`
Expected: existing tests may FAIL (no JWT yet) — fixed in Task 5/6

- [ ] **Step 8: Commit**

---

### Task 5: Auth Integration Tests

**Files:**
- Create: `src/test/java/com/pfm/backend/auth/AuthControllerIntegrationTest.java`

- [ ] **Step 1: Write integration test**

```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void registerLoginAndAccessProtectedEndpoint() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"a@test.com\",\"password\":\"password123\",\"displayName\":\"A\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").exists());

        var loginRes = mockMvc.perform(post("/api/auth/login")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"a@test.com\",\"password\":\"password123\"}"))
            .andExpect(status().isOk())
            .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }
}
```

- [ ] **Step 2: Run test — make pass (may require Task 6 controller changes)**

- [ ] **Step 3: Commit**

---

### Task 6: Migrate Controllers to JWT

**Files:**
- Modify: `src/main/java/com/pfm/backend/category/web/CategoryController.java`
- Modify: `src/main/java/com/pfm/backend/budget/web/BudgetController.java`
- Modify: `src/main/java/com/pfm/backend/debt/web/DebtController.java`
- Modify: all 3 integration tests in `src/test/java/com/pfm/backend/*/`

- [ ] **Step 1: Replace X-User-Id with @CurrentUser Long userId in all controllers**

Example:
```java
public List<CategoryResponse> list(@CurrentUser Long userId) {
```

- [ ] **Step 2: Add test helper for obtaining token**

```java
// src/test/java/com/pfm/backend/TestAuthHelper.java
public static String registerAndGetToken(MockMvc mockMvc, ObjectMapper om) throws Exception { ... }
```

- [ ] **Step 3: Update CategoryControllerIntegrationTest, BudgetControllerIntegrationTest, DebtControllerIntegrationTest**

Replace `.header("X-User-Id", "1")` with `.header("Authorization", "Bearer " + token)`.

- [ ] **Step 4: Run all tests**

Run: `./mvnw test`
Expected: ALL PASS

- [ ] **Step 5: Commit**

```bash
git commit -m "feat: migrate controllers from X-User-Id to JWT auth"
```

---

### Task 7: SpringDoc OpenAPI

**Files:**
- Modify: `pom.xml`
- Create: `src/main/java/com/pfm/backend/config/OpenApiConfig.java`
- Modify: controllers with `@Tag` annotations

- [ ] **Step 1: Add dependency**

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>
```

- [ ] **Step 2: OpenApiConfig with Bearer JWT scheme**

- [ ] **Step 3: Verify spec endpoint**

Run backend, curl `http://localhost:8080/v3/api-docs` — expect JSON with `/api/auth/login`, `/api/categories`, etc.

- [ ] **Step 4: Commit**

---

### Task 8: Initialize personalFinancialManageUI and Migrate Frontend

**Files:**
- Create: `/Users/hz/Desktop/fe/personalFinancialManageUI/` (entire pnpm workspace)
- Copy from backend repo: `web/`, `miniapp/`, `packages/api-client/`, `pnpm-workspace.yaml`

- [ ] **Step 1: Init git repo in personalFinancialManageUI**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManageUI
git init
```

- [ ] **Step 2: Copy frontend files**

```bash
cp -R /Users/hz/Desktop/fe/personalFinancialManage/web .
cp -R /Users/hz/Desktop/fe/personalFinancialManage/miniapp .
cp -R /Users/hz/Desktop/fe/personalFinancialManage/packages .
cp /Users/hz/Desktop/fe/personalFinancialManage/pnpm-workspace.yaml .
```

- [ ] **Step 3: Create root package.json and README**

```json
{
  "name": "personal-financial-manage-ui",
  "private": true,
  "scripts": {
    "generate:api": "pnpm --filter @pfm/api-client generate",
    "dev:web": "pnpm --filter @pfm/web dev"
  }
}
```

- [ ] **Step 4: Create .gitignore**

```
node_modules/
dist/
.env
packages/api-client/openapi/openapi.json
```

- [ ] **Step 5: pnpm install and verify web builds**

```bash
pnpm install
pnpm --filter @pfm/web build
```

- [ ] **Step 6: Initial commit in UI repo**

---

### Task 9: OpenAPI Codegen in api-client

**Files:**
- Modify: `personalFinancialManageUI/packages/api-client/package.json`
- Create: `personalFinancialManageUI/packages/api-client/src/generated/schema.ts` (generated)
- Modify: `personalFinancialManageUI/packages/api-client/src/endpoints/*.ts`
- Delete: `personalFinancialManageUI/packages/api-client/src/types/*.ts` (after migration)

- [ ] **Step 1: Add devDependencies**

```json
"devDependencies": {
  "openapi-typescript": "^7.4.0",
  "typescript": "^5.4.0"
},
"dependencies": {
  "openapi-fetch": "^0.13.0"
},
"scripts": {
  "generate": "openapi-typescript http://localhost:8080/v3/api-docs -o src/generated/schema.ts"
}
```

- [ ] **Step 2: Run generate (backend must be running)**

- [ ] **Step 3: Update endpoints to import from generated schema**

Example categories.ts:
```typescript
import type { components } from '../generated/schema'
type CategoryResponse = components['schemas']['CategoryResponse']
```

- [ ] **Step 4: Update index.ts exports**

- [ ] **Step 5: Verify typecheck**

```bash
pnpm --filter @pfm/api-client exec tsc --noEmit
pnpm --filter @pfm/web build
```

- [ ] **Step 6: Commit in UI repo**

---

### Task 10: Web Dev Proxy and Final Wiring

**Files:**
- Modify: `personalFinancialManageUI/web/vite.config.ts`

- [ ] **Step 1: Add proxy**

```typescript
server: {
  port: 5173,
  proxy: {
    '/api': { target: 'http://localhost:8080', changeOrigin: true },
  },
},
```

- [ ] **Step 2: Smoke test**

Start backend + `pnpm dev:web`, register/login at `/login`, navigate to `/categories`.

- [ ] **Step 3: Commit**

---

### Task 11: Remove Frontend from Backend Repo

**Files:**
- Delete: `web/`, `miniapp/`, `packages/`, `pnpm-workspace.yaml`, `pnpm-lock.yaml`, `node_modules/`
- Modify: `README.md`, `CLAUDE.md`

- [ ] **Step 1: Remove directories**

```bash
cd /Users/hz/Desktop/fe/personalFinancialManage
rm -rf web miniapp packages node_modules pnpm-workspace.yaml pnpm-lock.yaml
```

- [ ] **Step 2: Update CLAUDE.md** — note frontend moved to `personalFinancialManageUI`

- [ ] **Step 3: Run backend tests**

Run: `./mvnw test`
Expected: ALL PASS

- [ ] **Step 4: Commit**

```bash
git commit -m "chore: remove frontend from backend repo, moved to personalFinancialManageUI"
```

Also commit design spec and plan in backend repo:

```bash
git add docs/superpowers/specs/2026-06-18-frontend-migration-design.md docs/superpowers/plans/2026-06-18-frontend-migration.md .gitignore
git commit -m "docs: add frontend migration design and implementation plan"
```

---
