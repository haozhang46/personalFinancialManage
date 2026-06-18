package com.pfm.backend.budget.web.dto;

import jakarta.validation.constraints.NotBlank;

public record BudgetRequest(
        @NotBlank String yearMonth,
        String category,
        @NotBlank String amount
) {}
