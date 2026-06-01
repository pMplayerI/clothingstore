package com.clothingstore.repositories.cache;

import com.clothingstore.dtos.admin.metrics.AdminMetricsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminMetricsCacheTest {

    private final RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
    private final ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
    private final AdminMetricsCache adminMetricsCache = new AdminMetricsCache(redisTemplate);

    @Test
    void getReturnsCachedMetricsSnapshot() {
        AdminMetricsResponse cachedMetrics = metrics();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(AdminMetricsCache.CACHE_KEY)).thenReturn(cachedMetrics);

        Optional<AdminMetricsResponse> result = adminMetricsCache.get();

        assertThat(result).contains(cachedMetrics);
    }

    @Test
    void getDeletesInvalidMetricsSnapshotAndFallsBackToEmpty() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(AdminMetricsCache.CACHE_KEY)).thenReturn("invalid metrics payload");

        Optional<AdminMetricsResponse> result = adminMetricsCache.get();

        assertThat(result).isEmpty();
        verify(redisTemplate).delete(AdminMetricsCache.CACHE_KEY);
    }

    @Test
    void putStoresMetricsSnapshotWithShortTtl() {
        AdminMetricsResponse metrics = metrics();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        adminMetricsCache.put(metrics);

        verify(valueOperations).set(AdminMetricsCache.CACHE_KEY, metrics, Duration.ofSeconds(10));
    }

    private AdminMetricsResponse metrics() {
        return new AdminMetricsResponse(
                new AdminMetricsResponse.Summary(1, 1, 0, BigDecimal.ONE),
                List.of(new AdminMetricsResponse.ServiceMetrics(
                        "Prometheus",
                        "Ops/monitoring",
                        true,
                        List.of(new AdminMetricsResponse.MetricValue("Targets up", BigDecimal.ONE, "count"))
                ))
        );
    }
}
