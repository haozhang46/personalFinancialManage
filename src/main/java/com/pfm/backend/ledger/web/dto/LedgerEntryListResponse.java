package com.pfm.backend.ledger.web.dto;

import java.util.List;

public record LedgerEntryListResponse(List<LedgerEntryResponse> items, long total) {}
