package com.pfm.backend.ledger.web;

import com.pfm.backend.ledger.service.LedgerService;
import com.pfm.backend.ledger.web.dto.*;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@Tag(name = "Ledger")
@RestController
@RequestMapping("/api/ledger/entries")
@Validated
public class LedgerController {
    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @Operation(summary = "Create a manual ledger entry")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerEntryResponse create(@CurrentUser Long userId,
                                      @Valid @RequestBody CreateLedgerEntryRequest req) {
        return ledgerService.create(userId, req);
    }

    @Operation(summary = "List ledger entries with optional filters")
    @GetMapping
    public LedgerEntryListResponse list(@CurrentUser Long userId,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false) String entryType,
                                        @RequestParam(defaultValue = "0") @Min(0) int page,
                                        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ledgerService.list(userId, startDate, endDate, category, entryType, page, size);
    }

    @Operation(summary = "Update a ledger entry")
    @PutMapping("/{id}")
    public LedgerEntryResponse update(@CurrentUser Long userId,
                                      @PathVariable Long id,
                                      @Valid @RequestBody UpdateLedgerEntryRequest req) {
        return ledgerService.update(userId, id, req);
    }

    @Operation(summary = "Delete a ledger entry")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUser Long userId, @PathVariable Long id) {
        ledgerService.delete(userId, id);
    }
}
