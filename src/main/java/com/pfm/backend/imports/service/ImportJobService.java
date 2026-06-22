package com.pfm.backend.imports.service;

import com.pfm.backend.imports.domain.ImportJob;
import com.pfm.backend.imports.domain.ImportJobStatus;
import com.pfm.backend.imports.domain.ImportLedgerRow;
import com.pfm.backend.imports.mapper.ImportJobMapper;
import com.pfm.backend.imports.web.dto.ImportJobResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImportJobService {

    private static final String WECHAT_SOURCE = "WECHAT";

    private final ImportJobMapper importJobMapper;
    private final WeChatCsvParser weChatCsvParser;
    private final ImportJobQueue importJobQueue;

    public ImportJobService(ImportJobMapper importJobMapper,
                            WeChatCsvParser weChatCsvParser,
                            ImportJobQueue importJobQueue) {
        this.importJobMapper = importJobMapper;
        this.weChatCsvParser = weChatCsvParser;
        this.importJobQueue = importJobQueue;
    }

    public ImportJobResponse enqueueWeChatImport(Long userId, MultipartFile file) {
        String csv = readCsv(file);
        List<ImportLedgerRow> rows = weChatCsvParser.parse(csv);

        ImportJob job = new ImportJob();
        job.setUserId(userId);
        job.setSourceType(WECHAT_SOURCE);
        job.setOriginalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "wechat.csv");
        job.setStatus(ImportJobStatus.QUEUED);
        job.setTotalRows(rows.size());
        job.setImportedRows(0);
        job.setFailedRows(0);
        importJobMapper.insert(job);

        importJobQueue.publish(job.getId());

        return toResponse(importJobMapper.findByIdAndUserId(job.getId(), userId));
    }

    public ImportJobResponse getJob(Long userId, Long id) {
        ImportJob job = importJobMapper.findByIdAndUserId(id, userId);
        if (job == null) {
            throw new IllegalArgumentException("Import job not found");
        }
        return toResponse(job);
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
