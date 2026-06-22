package com.pfm.backend.imports.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class NoOpImportJobQueue implements ImportJobQueue {

    @Override
    public void publish(Long jobId) {
    }
}
