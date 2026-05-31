package com.clothingstore.adapters.web.admin.metrics;

import java.math.BigDecimal;
import java.util.List;

public record AdminMetricsResponse(
        Summary summary,
        List<ServiceMetrics> services
) {

    public record Summary(
            int totalServices,
            int upServices,
            int downServices,
            BigDecimal lastReloadSuccess
    ) {
    }

    public record ServiceMetrics(
            String name,
            String category,
            boolean up,
            List<MetricValue> metrics
    ) {
    }

    public record MetricValue(
            String label,
            BigDecimal value,
            String unit
    ) {
    }
}
