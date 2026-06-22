package com.pfm.backend.imports.domain;

public final class ImportJobStatus {
    public static final String QUEUED = "QUEUED";
    public static final String PROCESSING = "PROCESSING";
    public static final String DONE = "DONE";
    public static final String FAILED = "FAILED";

    private ImportJobStatus() {}
}
