package com.pfm.backend.debt.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RepaymentRequest(@NotBlank String amount, @NotBlank String paymentDate, String note) {}
