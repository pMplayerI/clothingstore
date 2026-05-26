package com.clothingstore.adapters.web.admin.metrics;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/metrics")
public class AdminMetricsController {

    private final RestTemplate restTemplate;
    private final String prometheusUrl;

    public AdminMetricsController(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${app.monitoring.prometheus-url}") String prometheusUrl
    ) {
        this.restTemplate = restTemplateBuilder
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(3))
                .build();
        this.prometheusUrl = prometheusUrl;
    }

    @GetMapping
    public AdminMetricsResponse metrics() {
        return new AdminMetricsResponse(List.of(metricsFor("backend"), metricsFor("worker")));
    }

    private AdminMetricsResponse.ServiceMetrics metricsFor(String job) {
        return new AdminMetricsResponse.ServiceMetrics(
                job,
                query("up{job=\"" + job + "\"}").map(value -> value.compareTo(BigDecimal.ZERO) > 0).orElse(false),
                query("process_uptime_seconds{job=\"" + job + "\"}").orElse(null),
                query("sum(jvm_memory_used_bytes{job=\"" + job + "\"})").orElse(null),
                query("sum(jvm_memory_max_bytes{job=\"" + job + "\"})").orElse(null),
                query("sum(http_server_requests_seconds_count{job=\"" + job + "\"})").orElse(null)
        );
    }

    private java.util.Optional<BigDecimal> query(String query) {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    prometheusUrl + "/api/v1/query?query={query}",
                    Map.class,
                    query
            );
            Map<?, ?> body = response.getBody();
            if (body == null || !"success".equals(body.get("status"))) {
                return java.util.Optional.empty();
            }
            Map<?, ?> data = (Map<?, ?>) body.get("data");
            List<?> result = (List<?>) data.get("result");
            if (result.isEmpty()) {
                return java.util.Optional.empty();
            }
            Map<?, ?> first = (Map<?, ?>) result.get(0);
            List<?> value = (List<?>) first.get("value");
            return java.util.Optional.of(new BigDecimal(String.valueOf(value.get(1))));
        } catch (RestClientException | ClassCastException | NullPointerException exception) {
            return java.util.Optional.empty();
        }
    }
}
