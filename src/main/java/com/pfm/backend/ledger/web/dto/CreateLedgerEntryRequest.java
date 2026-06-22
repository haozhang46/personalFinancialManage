package com.pfm.backend.ledger.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateLedgerEntryRequest(
        @NotBlank String entryDate,
        @NotBlank String entryType,
        @NotBlank String amount,
        @NotBlank String category,
        String merchantName,
        String paymentChannel,
        String note
) {}
