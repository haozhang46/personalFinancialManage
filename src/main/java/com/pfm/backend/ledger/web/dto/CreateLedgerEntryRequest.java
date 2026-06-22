package com.pfm.backend.ledger.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateLedgerEntryRequest(
        @NotNull LocalDate entryDate,
        @NotBlank @Pattern(regexp = "INCOME|EXPENSE") String entryType,
        @NotNull BigDecimal amount,
        @NotBlank String category,
        String merchantName,
        String paymentChannel,
        String note
) {}
