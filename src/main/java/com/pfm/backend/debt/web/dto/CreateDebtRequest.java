package com.pfm.backend.debt.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDebtRequest(
        @NotBlank String type,
        @NotBlank String name,
        @NotBlank String principal,
        Double interestRate,
        @NotBlank String installment,
        @NotBlank String startDate,
        String endDate,
        String note
) {}
