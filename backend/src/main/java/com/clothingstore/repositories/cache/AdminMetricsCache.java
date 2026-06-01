package com.clothingstore.repositories.cache;

import com.clothingstore.dtos.admin.metrics.AdminMetricsResponse;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class AdminMetricsCache {

    static final String CACHE_KEY = "admin:metrics:snapshot";
    static final Duration TTL = Duration.ofSeconds(10);

    private final RedisTemplate<String, Object> redisTemplate;

    public AdminMetricsCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Optional<AdminMetricsResponse> get() {
        try {
            return Optional.ofNullable((AdminMetricsResponse) redisTemplate.opsForValue().get(CACHE_KEY));
        } catch (SerializationException | RedisSystemException | ClassCastException exception) {
            redisTemplate.delete(CACHE_KEY);
            return Optional.empty();
        }
    }

    public void put(AdminMetricsResponse metrics) {
        try {
            redisTemplate.opsForValue().set(CACHE_KEY, metrics, TTL);
        } catch (SerializationException | RedisSystemException exception) {
            redisTemplate.delete(CACHE_KEY);
        }
    }
}
