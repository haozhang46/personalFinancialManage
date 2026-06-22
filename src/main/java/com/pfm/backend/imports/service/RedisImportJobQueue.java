package com.pfm.backend.imports.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisImportJobQueue implements ImportJobQueue {

    static final String QUEUE_KEY = "finance:import:jobs";

    private final StringRedisTemplate redisTemplate;

    public RedisImportJobQueue(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void publish(Long jobId) {
        redisTemplate.opsForList().rightPush(QUEUE_KEY, String.valueOf(jobId));
    }

    @Override
    public Long poll() {
        String jobId = redisTemplate.opsForList().leftPop(QUEUE_KEY);
        return jobId != null ? Long.valueOf(jobId) : null;
    }
}
