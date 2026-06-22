package com.pfm.backend.ledger.web.dto;

import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateLedgerEntryRequest(
        LocalDate entryDate,
        @Pattern(regexp = "INCOME|EXPENSE") String entryType,
        BigDecimal amount,
        String category,
        String merchantName,
        String paymentChannel,
        String note
) {}
