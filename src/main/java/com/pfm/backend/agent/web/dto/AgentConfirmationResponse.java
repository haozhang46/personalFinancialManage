package com.pfm.backend.agent.web.dto;

import java.util.Map;

public record AgentConfirmationResponse(
        Long id,
        String type,
        String description,
        Map<String, Object> payload,
        String createdAt
) {}
