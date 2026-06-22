package com.pfm.backend.ledger.web.dto;

public record UpdateLedgerEntryRequest(
        String entryDate,
        String entryType,
        String amount,
        String category,
        String merchantName,
        String paymentChannel,
        String note
) {}
