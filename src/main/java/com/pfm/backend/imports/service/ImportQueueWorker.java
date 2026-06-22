package com.pfm.backend.imports.service;

import org.springframework.stereotype.Component;

@Component
public class ImportQueueWorker {

    private final ImportJobQueue importJobQueue;
    private final ImportJobService importJobService;

    public ImportQueueWorker(ImportJobQueue importJobQueue, ImportJobService importJobService) {
        this.importJobQueue = importJobQueue;
        this.importJobService = importJobService;
    }

    public boolean processNextJob() {
        Long jobId = importJobQueue.poll();
        if (jobId == null) {
            return false;
        }
        importJobService.process(jobId);
        return true;
    }
}
