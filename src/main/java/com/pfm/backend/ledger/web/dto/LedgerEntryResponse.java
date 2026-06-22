package com.pfm.backend.ledger.web.dto;

public record LedgerEntryResponse(
        Long id,
        Long userId,
        String entryDate,
        String entryType,
        String amount,
        String category,
        String merchantName,
        String paymentChannel,
        String sourceType,
        String note,
        String createdAt
) {}
