package com.pfm.backend.imports.service;

public interface ImportJobQueue {
    void publish(Long jobId);

    Long poll();
}
