package com.pfm.backend.debt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.pfm.backend.support.JwtTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DebtControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void createDebt() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "debt@test.com");

        mockMvc.perform(post("/api/debts")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .header("X-User-Id", auth.userId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"BORROW\",\"name\":\"房贷\",\"principal\":\"500000.00\",\"interestRate\":4.2,\"installment\":\"4500.00\",\"startDate\":\"2025-01-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("房贷"));
    }
}
