package com.pfm.backend.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pfm.backend.auth.service.AuthService;
import com.pfm.backend.auth.web.dto.LoginRequest;
import com.pfm.backend.auth.web.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired AuthService authService;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void registerCreatesUserAndReturnsToken() {
        var res = authService.register(new RegisterRequest("u@test.com", "password123", "User"));
        assertThat(res.token()).isNotBlank();
        assertThat(res.user().email()).isEqualTo("u@test.com");
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void loginWithValidCredentialsReturnsToken() {
        authService.register(new RegisterRequest("u@test.com", "password123", "User"));
        var res = authService.login(new LoginRequest("u@test.com", "password123"));
        assertThat(res.token()).isNotBlank();
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void loginWithWrongPasswordThrows() {
        authService.register(new RegisterRequest("u@test.com", "password123", "User"));
        assertThatThrownBy(() -> authService.login(new LoginRequest("u@test.com", "wrongpassword")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid credentials");
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void duplicateEmailOnRegisterThrows() {
        authService.register(new RegisterRequest("u@test.com", "password123", "User"));
        assertThatThrownBy(() -> authService.register(new RegisterRequest("u@test.com", "password456", "Other")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already registered");
    }
}
