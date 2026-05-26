package com.clothingstore.adapters.web.admin.metrics;

import java.math.BigDecimal;
import java.util.List;

public record AdminMetricsResponse(List<ServiceMetrics> services) {

    public record ServiceMetrics(
            String name,
            boolean up,
            BigDecimal uptimeSeconds,
            BigDecimal memoryUsedBytes,
            BigDecimal memoryMaxBytes,
            BigDecimal requestCount
    ) {
    }
}
