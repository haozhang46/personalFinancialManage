package com.pfm.backend.analytics;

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
class MonthlyStatsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void monthlyStatsAggregatesTotalsAndDailyBreakdown() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "monthly-stats@test.com");
        seedEntry(auth, "2026-04-30", "EXPENSE", "999.00", "餐饮");
        seedEntry(auth, "2026-05-01", "INCOME", "1000.00", "工资");
        seedEntry(auth, "2026-05-01", "EXPENSE", "100.00", "餐饮");
        seedEntry(auth, "2026-05-15", "INCOME", "5000.00", "工资");
        seedEntry(auth, "2026-05-15", "EXPENSE", "88.50", "餐饮");
        seedEntry(auth, "2026-05-15", "EXPENSE", "50.00", "交通");

        mockMvc.perform(get("/api/analytics/monthly")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .param("yearMonth", "2026-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yearMonth").value("2026-05"))
                .andExpect(jsonPath("$.incomeTotal").value("6000.00"))
                .andExpect(jsonPath("$.expenseTotal").value("238.50"))
                .andExpect(jsonPath("$.netCashflow").value("5761.50"))
                .andExpect(jsonPath("$.topCategories.length()").value(2))
                .andExpect(jsonPath("$.topCategories[0].category").value("餐饮"))
                .andExpect(jsonPath("$.topCategories[0].amount").value("188.50"))
                .andExpect(jsonPath("$.topCategories[1].category").value("交通"))
                .andExpect(jsonPath("$.topCategories[1].amount").value("50.00"))
                .andExpect(jsonPath("$.dailyBreakdown.length()").value(2))
                .andExpect(jsonPath("$.dailyBreakdown[0].date").value("2026-05-01"))
                .andExpect(jsonPath("$.dailyBreakdown[0].income").value("1000.00"))
                .andExpect(jsonPath("$.dailyBreakdown[0].expense").value("100.00"))
                .andExpect(jsonPath("$.dailyBreakdown[1].date").value("2026-05-15"))
                .andExpect(jsonPath("$.dailyBreakdown[1].income").value("5000.00"))
                .andExpect(jsonPath("$.dailyBreakdown[1].expense").value("138.50"));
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
