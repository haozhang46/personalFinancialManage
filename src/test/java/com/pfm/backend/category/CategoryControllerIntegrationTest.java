package com.pfm.backend.category;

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
class CategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void createAndListCategories() throws Exception {
        var auth = JwtTestSupport.register(mockMvc, "cat@test.com");

        mockMvc.perform(post("/api/categories")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .header("X-User-Id", auth.userId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"餐饮\",\"type\":\"EXPENSE\",\"icon\":\"food\",\"sortOrder\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("餐饮"));

        mockMvc.perform(get("/api/categories")
                        .header("Authorization", JwtTestSupport.bearer(auth.token()))
                        .header("X-User-Id", auth.userId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("餐饮"));
    }
}
