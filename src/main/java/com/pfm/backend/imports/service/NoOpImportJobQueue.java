package com.pfm.backend.imports.service;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class NoOpImportJobQueue implements ImportJobQueue {

    private final Queue<Long> pendingJobIds = new ConcurrentLinkedQueue<>();

    @Override
    public void publish(Long jobId) {
        pendingJobIds.add(jobId);
    }

    @Override
    public Long poll() {
        return pendingJobIds.poll();
    }
}
