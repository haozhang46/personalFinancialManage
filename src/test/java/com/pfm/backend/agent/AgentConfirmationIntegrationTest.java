package com.pfm.backend.agent;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pfm.backend.agent.domain.AgentConfirmation;
import com.pfm.backend.agent.mapper.AgentConfirmationMapper;
import com.pfm.backend.support.JwtTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AgentConfirmationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AgentConfirmationMapper agentConfirmationMapper;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void approveRemovesPendingConfirmation() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "agent-approve@test.com");
        Long id = seedPendingConfirmation(auth.userId(), "CREATE_ENTRY", "Confirm expense entry", "{\"amount\":\"88.00\"}");

        mockMvc.perform(get("/api/agent/confirmations")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].type").value("CREATE_ENTRY"))
                .andExpect(jsonPath("$[0].description").value("Confirm expense entry"))
                .andExpect(jsonPath("$[0].payload.amount").value("88.00"))
                .andExpect(jsonPath("$[0].createdAt").exists());

        mockMvc.perform(post("/api/agent/confirmations/" + id + "/approve")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/agent/confirmations")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void rejectRemovesPendingConfirmation() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "agent-reject@test.com");
        Long id = seedPendingConfirmation(auth.userId(), "DELETE_ENTRY", "Confirm delete", "{}");

        mockMvc.perform(post("/api/agent/confirmations/" + id + "/reject")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/agent/confirmations")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void approveUnknownConfirmationReturnsNotFound() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "agent-notfound@test.com");

        mockMvc.perform(post("/api/agent/confirmations/99999/approve")
                        .header("Authorization", JwtTestSupport.bearer(auth.token())))
                .andExpect(status().isNotFound());
    }

    private Long seedPendingConfirmation(Long userId, String type, String description, String payload) {
        AgentConfirmation confirmation = new AgentConfirmation();
        confirmation.setUserId(userId);
        confirmation.setType(type);
        confirmation.setDescription(description);
        confirmation.setPayload(payload);
        confirmation.setStatus("PENDING");
        agentConfirmationMapper.insert(confirmation);
        return confirmation.getId();
    }
}
