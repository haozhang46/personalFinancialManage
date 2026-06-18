package com.pfm.backend.budget;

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
class BudgetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void setAndGetBudget() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "budget@test.com");

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .header("X-User-Id", auth.userId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"yearMonth\":\"2026-05\",\"category\":\"餐饮\",\"amount\":\"3000.00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("3000.00"));
    }
}
