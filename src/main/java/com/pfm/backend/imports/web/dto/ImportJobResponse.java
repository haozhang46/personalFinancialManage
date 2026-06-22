package com.pfm.backend.imports.web.dto;

public record ImportJobResponse(
        Long id,
        String status,
        String originalFilename,
        int totalRows,
        int importedRows,
        int failedRows,
        String errorMessage,
        String createdAt,
        String completedAt
) {}
