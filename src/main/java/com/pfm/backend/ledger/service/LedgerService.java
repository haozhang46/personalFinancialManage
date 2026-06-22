package com.pfm.backend.ledger.service;

import com.pfm.backend.ledger.domain.LedgerEntry;
import com.pfm.backend.ledger.mapper.LedgerEntryMapper;
import com.pfm.backend.ledger.web.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LedgerService {
    private final LedgerEntryMapper ledgerEntryMapper;

    public LedgerService(LedgerEntryMapper ledgerEntryMapper) {
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    public LedgerEntryResponse create(Long userId, CreateLedgerEntryRequest req) {
        LedgerEntry entry = new LedgerEntry();
        entry.setUserId(userId);
        entry.setEntryDate(LocalDate.parse(req.entryDate()));
        entry.setEntryType(req.entryType());
        entry.setAmount(new BigDecimal(req.amount()));
        entry.setCategory(req.category());
        entry.setMerchantName(req.merchantName());
        entry.setPaymentChannel(req.paymentChannel());
        entry.setSourceType("MANUAL");
        entry.setNote(req.note());
        ledgerEntryMapper.insert(entry);
        return toResponse(ledgerEntryMapper.findByIdAndUserId(entry.getId(), userId));
    }

    public LedgerEntryListResponse list(Long userId, LocalDate startDate, LocalDate endDate,
                                        String category, String entryType, int page, int size) {
        int offset = page * size;
        List<LedgerEntry> entries = ledgerEntryMapper.findByFilter(
                userId, startDate, endDate, category, entryType, size, offset);
        long total = ledgerEntryMapper.countByFilter(userId, startDate, endDate, category, entryType);
        List<LedgerEntryResponse> items = entries.stream().map(this::toResponse).toList();
        return new LedgerEntryListResponse(items, total);
    }

    public LedgerEntryResponse update(Long userId, Long id, UpdateLedgerEntryRequest req) {
        LedgerEntry entry = ledgerEntryMapper.findByIdAndUserId(id, userId);
        if (entry == null) {
            throw new IllegalArgumentException("Ledger entry not found");
        }
        if (req.entryDate() != null) entry.setEntryDate(LocalDate.parse(req.entryDate()));
        if (req.entryType() != null) entry.setEntryType(req.entryType());
        if (req.amount() != null) entry.setAmount(new BigDecimal(req.amount()));
        if (req.category() != null) entry.setCategory(req.category());
        if (req.merchantName() != null) entry.setMerchantName(req.merchantName());
        if (req.paymentChannel() != null) entry.setPaymentChannel(req.paymentChannel());
        if (req.note() != null) entry.setNote(req.note());
        ledgerEntryMapper.update(entry);
        return toResponse(entry);
    }

    public void delete(Long userId, Long id) {
        LedgerEntry entry = ledgerEntryMapper.findByIdAndUserId(id, userId);
        if (entry == null) {
            throw new IllegalArgumentException("Ledger entry not found");
        }
        ledgerEntryMapper.delete(id, userId);
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getUserId(),
                entry.getEntryDate().toString(),
                entry.getEntryType(),
                entry.getAmount().toPlainString(),
                entry.getCategory(),
                entry.getMerchantName(),
                entry.getPaymentChannel(),
                entry.getSourceType(),
                entry.getNote(),
                entry.getCreatedAt().toString()
        );
    }
}
