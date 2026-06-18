package com.pfm.backend.debt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DebtControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createDebt() throws Exception {
        mockMvc.perform(post("/api/debts")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"BORROW\",\"name\":\"房贷\",\"principal\":\"500000.00\",\"interestRate\":4.2,\"installment\":\"4500.00\",\"startDate\":\"2025-01-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("房贷"));
    }
}
