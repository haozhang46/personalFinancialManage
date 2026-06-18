package com.pfm.backend.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

public final class JwtTestSupport {

    private JwtTestSupport() {}

    public record AuthCredentials(String token, Long userId) {}

    public static String bearer(String token) {
        return "Bearer " + token;
    }

    public static AuthCredentials register(MockMvc mockMvc, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "email":"%s",
                                  "password":"password123",
                                  "displayName":"Test User"
                                }
                                """
                                        .formatted(email)))
                .andExpect(status().isCreated())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        Number userId = JsonPath.read(body, "$.user.id");
        return new AuthCredentials(JsonPath.read(body, "$.token"), userId.longValue());
    }
}
