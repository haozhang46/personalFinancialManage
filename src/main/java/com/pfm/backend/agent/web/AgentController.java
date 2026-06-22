package com.pfm.backend.agent.web;

import com.pfm.backend.agent.service.AgentConfirmationService;
import com.pfm.backend.agent.service.AgentContextService;
import com.pfm.backend.agent.web.dto.AgentConfirmationResponse;
import com.pfm.backend.agent.web.dto.AgentContextResponse;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Agent")
@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final AgentContextService agentContextService;
    private final AgentConfirmationService agentConfirmationService;

    public AgentController(
            AgentContextService agentContextService, AgentConfirmationService agentConfirmationService) {
        this.agentContextService = agentContextService;
        this.agentConfirmationService = agentConfirmationService;
    }

    @Operation(summary = "Get financial snapshot for AI consumption")
    @GetMapping("/context")
    public AgentContextResponse context(
            @CurrentUser Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return agentContextService.build(userId, startDate, endDate);
    }

    @Operation(summary = "List pending agent confirmations")
    @GetMapping("/confirmations")
    public List<AgentConfirmationResponse> confirmations(@CurrentUser Long userId) {
        return agentConfirmationService.listPending(userId);
    }

    @Operation(summary = "Approve a pending agent confirmation")
    @PostMapping("/confirmations/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(@CurrentUser Long userId, @PathVariable Long id) {
        agentConfirmationService.approve(userId, id);
    }

    @Operation(summary = "Reject a pending agent confirmation")
    @PostMapping("/confirmations/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@CurrentUser Long userId, @PathVariable Long id) {
        agentConfirmationService.reject(userId, id);
    }
}
