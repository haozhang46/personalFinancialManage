package com.pfm.backend.agent;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class AgentContextIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void agentContextReturnsFinancialSnapshot() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "agent-context@test.com");
        seedEntry(auth, "2026-05-15", "INCOME", "5000.00", "工资");
        seedEntry(auth, "2026-05-15", "EXPENSE", "200.00", "餐饮");
        seedEntry(auth, "2026-05-16", "EXPENSE", "150.00", "交通");

        mockMvc.perform(post("/api/budgets")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"yearMonth\":\"2026-05\",\"category\":\"餐饮\",\"amount\":\"100.00\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/debts")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type":"BORROW",
                                  "name":"房贷",
                                  "principal":"500000.00",
                                  "interestRate":4.2,
                                  "installment":"4500.00",
                                  "startDate":"2025-01-01"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/agent/context")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .param("startDate", "2026-05-15")
                        .param("endDate", "2026-05-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period.startDate").value("2026-05-15"))
                .andExpect(jsonPath("$.period.endDate").value("2026-05-16"))
                .andExpect(jsonPath("$.highlights").isArray())
                .andExpect(jsonPath("$.highlights[0]").exists())
                .andExpect(jsonPath("$.dailySnapshots.length()").value(2))
                .andExpect(jsonPath("$.dailySnapshots[0].date").value("2026-05-15"))
                .andExpect(jsonPath("$.dailySnapshots[0].incomeTotal").value("5000.00"))
                .andExpect(jsonPath("$.dailySnapshots[0].expenseTotal").value("200.00"))
                .andExpect(jsonPath("$.dailySnapshots[0].topCategories[0].category").value("餐饮"))
                .andExpect(jsonPath("$.dailySnapshots[1].date").value("2026-05-16"))
                .andExpect(jsonPath("$.budgetStatus.totalBudget").value("100.00"))
                .andExpect(jsonPath("$.budgetStatus.totalSpent").exists())
                .andExpect(jsonPath("$.budgetStatus.remaining").exists())
                .andExpect(jsonPath("$.debts.length()").value(1))
                .andExpect(jsonPath("$.debts[0].name").value("房贷"))
                .andExpect(jsonPath("$.debts[0].remainingPrincipal").value("500000.00"))
                .andExpect(jsonPath("$.debts[0].monthlyPayment").value("4500.00"));
    }

    private void seedEntry(JwtTestSupport.AuthCredentials auth, String date, String type, String amount, String category)
            throws Exception {
        mockMvc.perform(post("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "entryDate":"%s",
                                  "entryType":"%s",
                                  "amount":"%s",
                                  "category":"%s"
                                }
                                """
                                .formatted(date, type, amount, category)))
                .andExpect(status().isCreated());
    }
}
