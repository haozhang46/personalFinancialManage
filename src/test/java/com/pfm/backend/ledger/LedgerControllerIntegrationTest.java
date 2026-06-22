package com.pfm.backend.ledger;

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
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class LedgerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void createListUpdateAndDeleteEntry() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "ledger@test.com");

        MvcResult createResult = mockMvc.perform(post("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "entryDate":"2026-05-15",
                                  "entryType":"EXPENSE",
                                  "amount":"88.50",
                                  "category":"餐饮",
                                  "merchantName":"星巴克",
                                  "paymentChannel":"WECHAT",
                                  "note":"咖啡"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.entryDate").value("2026-05-15"))
                .andExpect(jsonPath("$.entryType").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value("88.50"))
                .andExpect(jsonPath("$.category").value("餐饮"))
                .andExpect(jsonPath("$.merchantName").value("星巴克"))
                .andExpect(jsonPath("$.paymentChannel").value("WECHAT"))
                .andExpect(jsonPath("$.sourceType").value("MANUAL"))
                .andExpect(jsonPath("$.note").value("咖啡"))
                .andExpect(jsonPath("$.userId").value(auth.userId()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        Number id = com.jayway.jsonpath.JsonPath.read(body, "$.id");

        mockMvc.perform(get("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .param("startDate", "2026-05-01")
                        .param("endDate", "2026-05-31")
                        .param("category", "餐饮")
                        .param("entryType", "EXPENSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(id.intValue()))
                .andExpect(jsonPath("$.items[0].amount").value("88.50"));

        mockMvc.perform(put("/api/ledger/entries/" + id)
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount":"99.00",
                                  "note":"更新备注"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value("99.00"))
                .andExpect(jsonPath("$.note").value("更新备注"))
                .andExpect(jsonPath("$.category").value("餐饮"));

        mockMvc.perform(delete("/api/ledger/entries/" + id)
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void updateAndDeleteRequireUserScope() throws Exception {
        var owner = JwtTestSupport.register(mockMvc, "owner@test.com");
        var other = JwtTestSupport.register(mockMvc, "other@test.com");

        MvcResult createResult = mockMvc.perform(post("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(owner.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "entryDate":"2026-05-01",
                                  "entryType":"EXPENSE",
                                  "amount":"10.00",
                                  "category":"餐饮"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = com.jayway.jsonpath.JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/api/ledger/entries/" + id)
                        .header("Authorization", JwtTestSupport.bearer(other.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":\"20.00\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/ledger/entries/" + id)
                        .header("Authorization", JwtTestSupport.bearer(other.token())))
                .andExpect(status().isNotFound());
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void createRejectsInvalidEntryType() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "validate-type@test.com");

        mockMvc.perform(post("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "entryDate":"2026-05-15",
                                  "entryType":"INVALID",
                                  "amount":"10.00",
                                  "category":"餐饮"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[0]").value(org.hamcrest.Matchers.containsString("entryType")));
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void createRejectsInvalidAmountAndPagination() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "validate-parse@test.com");

        mockMvc.perform(post("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "entryDate":"2026-05-15",
                                  "entryType":"EXPENSE",
                                  "amount":"not-a-number",
                                  "category":"餐饮"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/ledger/entries")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
