package com.pfm.backend.imports.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ImportLedgerRow(
        LocalDate date,
        String entryType,
        BigDecimal amount,
        String category,
        String merchantName,
        String paymentChannel,
        String sourceReference
) {}
