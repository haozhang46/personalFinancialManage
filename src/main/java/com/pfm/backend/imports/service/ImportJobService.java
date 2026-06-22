package com.pfm.backend.imports.service;

import com.pfm.backend.imports.domain.ImportJob;
import com.pfm.backend.imports.domain.ImportJobStatus;
import com.pfm.backend.imports.domain.ImportLedgerRow;
import com.pfm.backend.imports.mapper.ImportJobMapper;
import com.pfm.backend.imports.web.dto.ImportJobResponse;
import com.pfm.backend.ledger.domain.LedgerEntry;
import com.pfm.backend.ledger.mapper.LedgerEntryMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImportJobService {

    private static final String WECHAT_SOURCE = "WECHAT";
    static final String LEDGER_SOURCE_WECHAT_CSV = "WECHAT_CSV";

    private final ImportJobMapper importJobMapper;
    private final WeChatCsvParser weChatCsvParser;
    private final ImportJobQueue importJobQueue;
    private final LedgerEntryMapper ledgerEntryMapper;

    public ImportJobService(ImportJobMapper importJobMapper,
                            WeChatCsvParser weChatCsvParser,
                            ImportJobQueue importJobQueue,
                            LedgerEntryMapper ledgerEntryMapper) {
        this.importJobMapper = importJobMapper;
        this.weChatCsvParser = weChatCsvParser;
        this.importJobQueue = importJobQueue;
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    public ImportJobResponse enqueueWeChatImport(Long userId, MultipartFile file) {
        String csv = readCsv(file);
        List<ImportLedgerRow> rows = weChatCsvParser.parse(csv);

        ImportJob job = new ImportJob();
        job.setUserId(userId);
        job.setSourceType(WECHAT_SOURCE);
        job.setOriginalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "wechat.csv");
        job.setFileContent(csv);
        job.setStatus(ImportJobStatus.QUEUED);
        job.setTotalRows(rows.size());
        job.setImportedRows(0);
        job.setFailedRows(0);
        importJobMapper.insert(job);

        importJobQueue.publish(job.getId());

        return toResponse(importJobMapper.findByIdAndUserId(job.getId(), userId));
    }

    @Transactional
    public void process(Long jobId) {
        ImportJob job = importJobMapper.findById(jobId);
        if (job == null) {
            throw new IllegalArgumentException("Import job not found");
        }

        importJobMapper.updateStatus(jobId, ImportJobStatus.PROCESSING);

        try {
            String csv = job.getFileContent();
            if (csv == null || csv.isBlank()) {
                throw new IllegalArgumentException("Import job has no stored CSV content");
            }

            List<ImportLedgerRow> rows = weChatCsvParser.parse(csv);
            int importedRows = 0;
            int failedRows = 0;

            for (ImportLedgerRow row : rows) {
                try {
                    LedgerEntry entry = toLedgerEntry(job.getUserId(), row);
                    ledgerEntryMapper.insertIgnoreDuplicate(entry);
                    importedRows++;
                } catch (RuntimeException exception) {
                    failedRows++;
                }
            }

            job.setStatus(ImportJobStatus.DONE);
            job.setImportedRows(importedRows);
            job.setFailedRows(failedRows);
            job.setErrorMessage(null);
            job.setCompletedAt(LocalDateTime.now());
            importJobMapper.updateResult(job);
        } catch (RuntimeException exception) {
            job.setStatus(ImportJobStatus.FAILED);
            job.setErrorMessage(truncateError(exception.getMessage()));
            job.setCompletedAt(LocalDateTime.now());
            importJobMapper.updateResult(job);
        }
    }

    public ImportJobResponse getJob(Long userId, Long id) {
        ImportJob job = importJobMapper.findByIdAndUserId(id, userId);
        if (job == null) {
            throw new IllegalArgumentException("Import job not found");
        }
        return toResponse(job);
    }

    private LedgerEntry toLedgerEntry(Long userId, ImportLedgerRow row) {
        LedgerEntry entry = new LedgerEntry();
        entry.setUserId(userId);
        entry.setEntryDate(row.date());
        entry.setEntryType(row.entryType());
        entry.setAmount(row.amount());
        entry.setCategory(row.category());
        entry.setMerchantName(row.merchantName());
        entry.setPaymentChannel(row.paymentChannel());
        entry.setSourceType(LEDGER_SOURCE_WECHAT_CSV);
        entry.setSourceReference(row.sourceReference());
        return entry;
    }

    private String truncateError(String message) {
        if (message == null) {
            return "Import failed";
        }
        return message.length() <= 500 ? message : message.substring(0, 500);
    }

    private String readCsv(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Failed to read CSV file");
        }
    }

    private ImportJobResponse toResponse(ImportJob job) {
        return new ImportJobResponse(
                job.getId(),
                job.getStatus(),
                job.getOriginalFilename(),
                job.getTotalRows(),
                job.getImportedRows(),
                job.getFailedRows(),
                job.getErrorMessage(),
                job.getCreatedAt() != null ? job.getCreatedAt().toString() : null,
                job.getCompletedAt() != null ? job.getCompletedAt().toString() : null
        );
    }
}
