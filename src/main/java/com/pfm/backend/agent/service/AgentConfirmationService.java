package com.pfm.backend.agent.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pfm.backend.agent.domain.AgentConfirmation;
import com.pfm.backend.agent.mapper.AgentConfirmationMapper;
import com.pfm.backend.agent.web.dto.AgentConfirmationResponse;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AgentConfirmationService {
    private static final TypeReference<Map<String, Object>> PAYLOAD_TYPE = new TypeReference<>() {};

    private final AgentConfirmationMapper agentConfirmationMapper;
    private final ObjectMapper objectMapper;

    public AgentConfirmationService(AgentConfirmationMapper agentConfirmationMapper, ObjectMapper objectMapper) {
        this.agentConfirmationMapper = agentConfirmationMapper;
        this.objectMapper = objectMapper;
    }

    public List<AgentConfirmationResponse> listPending(Long userId) {
        return agentConfirmationMapper.findPendingByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public void approve(Long userId, Long id) {
        updateStatus(userId, id, "APPROVED");
    }

    public void reject(Long userId, Long id) {
        updateStatus(userId, id, "REJECTED");
    }

    private void updateStatus(Long userId, Long id, String status) {
        int updated = agentConfirmationMapper.updateStatus(id, userId, status);
        if (updated == 0) {
            throw new IllegalArgumentException("Confirmation not found");
        }
    }

    private AgentConfirmationResponse toResponse(AgentConfirmation confirmation) {
        return new AgentConfirmationResponse(
                confirmation.getId(),
                confirmation.getType(),
                confirmation.getDescription(),
                parsePayload(confirmation.getPayload()),
                confirmation.getCreatedAt().toString());
    }

    private Map<String, Object> parsePayload(String payload) {
        try {
            return objectMapper.readValue(payload, PAYLOAD_TYPE);
        } catch (Exception exception) {
            throw new IllegalStateException("Invalid confirmation payload", exception);
        }
    }
}
