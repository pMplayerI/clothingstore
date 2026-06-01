package com.clothingstore.services.admin.metrics;

import com.clothingstore.dtos.admin.metrics.AdminMetricsResponse;
import com.clothingstore.repositories.cache.AdminMetricsCache;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdminMetricsService {

    private final RestTemplate restTemplate;
    private final String prometheusUrl;
    private final AdminMetricsCache adminMetricsCache;

    public AdminMetricsService(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${app.monitoring.prometheus-url}") String prometheusUrl,
            AdminMetricsCache adminMetricsCache
    ) {
        this.restTemplate = restTemplateBuilder
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(3))
                .build();
        this.prometheusUrl = prometheusUrl;
        this.adminMetricsCache = adminMetricsCache;
    }

    public AdminMetricsResponse metrics() {
        Optional<AdminMetricsResponse> cachedMetrics = adminMetricsCache.get();
        if (cachedMetrics.isPresent()) {
            return cachedMetrics.get();
        }

        AdminMetricsResponse metrics = fetchMetrics();
        adminMetricsCache.put(metrics);
        return metrics;
    }

    private AdminMetricsResponse fetchMetrics() {
        List<AdminMetricsResponse.ServiceMetrics> services = List.of(
                springService("backend", "Core app", "Backend API"),
                springService("worker", "Core app", "Worker"),
                probeService("frontend", "Edge/UI", "Frontend", "http://nginx/"),
                exporterService("nginx", "Edge/UI", "NGINX", List.of(
                        metric("Active connections", "nginx_connections_active", "count"),
                        metric("Requests", "nginx_http_requests_total", "count"),
                        metric("Reading", "nginx_connections_reading", "count"),
                        metric("Writing", "nginx_connections_writing", "count"),
                        metric("Waiting", "nginx_connections_waiting", "count")
                )),
                exporterService("mariadb", "Data/storage", "MariaDB", List.of(
                        metric("Connections", "mysql_global_status_threads_connected", "count"),
                        metric("Queries", "mysql_global_status_queries", "count"),
                        metric("Buffer pool bytes", "mysql_global_variables_innodb_buffer_pool_size", "bytes"),
                        metric("Uptime", "mysql_global_status_uptime", "seconds")
                )),
                exporterService("redis", "Data/storage", "Redis", List.of(
                        metric("Used memory", "redis_memory_used_bytes", "bytes"),
                        metric("Keys", "sum(redis_db_keys)", "count"),
                        metric("Connected clients", "redis_connected_clients", "count"),
                        metric("Commands", "redis_commands_processed_total", "count"),
                        metric("Evictions", "redis_evicted_keys_total", "count")
                )),
                exporterService("kafka", "Data/storage", "Kafka", List.of(
                        metric("Topics", "count(count by (topic) (kafka_topic_partitions))", "count"),
                        metric("Partitions", "sum(kafka_topic_partitions)", "count"),
                        metric("Current offsets", "sum(kafka_topic_partition_current_offset)", "count"),
                        metric("Consumer lag", "sum(kafka_consumergroup_lag)", "count")
                )),
                minioService(),
                exporterService("prometheus", "Ops/monitoring", "Prometheus", List.of(
                        metric("Targets up", "sum(up)", "count"),
                        metric("Targets down", "count(up) - sum(up)", "count"),
                        metric("Last reload success", "prometheus_config_last_reload_successful", "boolean"),
                        metric("TSDB head series", "prometheus_tsdb_head_series", "count")
                )),
                probeService("phpmyadmin", "Ops/monitoring", "phpMyAdmin", "http://phpmyadmin/"),
                probeService("kafka-ui", "Ops/monitoring", "Kafka UI", "http://kafka-ui:8080/"),
                probeService("redisinsight", "Ops/monitoring", "RedisInsight", "http://redisinsight:5540/"),
                probeService("minio-console", "Ops/monitoring", "MinIO Console", "http://minio:9001/")
        );

        int upServices = (int) services.stream().filter(AdminMetricsResponse.ServiceMetrics::up).count();
        AdminMetricsResponse.Summary summary = new AdminMetricsResponse.Summary(
                services.size(),
                upServices,
                services.size() - upServices,
                query("prometheus_config_last_reload_successful").orElse(null)
        );
        return new AdminMetricsResponse(summary, services);
    }

    private AdminMetricsResponse.ServiceMetrics springService(String job, String category, String name) {
        return new AdminMetricsResponse.ServiceMetrics(
                name,
                category,
                isUp(job),
                List.of(
                        metricValue("Uptime", query("process_uptime_seconds{job=\"" + job + "\"}"), "seconds"),
                        metricValue("Memory used", query("sum(jvm_memory_used_bytes{job=\"" + job + "\"})"), "bytes"),
                        metricValue("Memory max", query("sum(jvm_memory_max_bytes{job=\"" + job + "\"})"), "bytes"),
                        metricValue("HTTP requests", query("sum(http_server_requests_seconds_count{job=\"" + job + "\"})"), "count"),
                        metricValue("HTTP p95", query("histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket{job=\"" + job + "\"}[5m])) by (le))"), "seconds")
                )
        );
    }

    private AdminMetricsResponse.ServiceMetrics probeService(String key, String category, String name, String target) {
        return new AdminMetricsResponse.ServiceMetrics(
                name,
                category,
                query("probe_success{target=\"" + target + "\"}").map(value -> value.compareTo(BigDecimal.ZERO) > 0).orElse(false),
                List.of(
                        metricValue("Probe success", query("probe_success{target=\"" + target + "\"}"), "boolean"),
                        metricValue("Probe duration", query("probe_duration_seconds{target=\"" + target + "\"}"), "seconds"),
                        metricValue("HTTP status", query("probe_http_status_code{target=\"" + target + "\"}"), "count")
                )
        );
    }

    private AdminMetricsResponse.ServiceMetrics exporterService(String job, String category, String name, List<MetricDefinition> metricDefinitions) {
        List<AdminMetricsResponse.MetricValue> metrics = new ArrayList<>();
        for (MetricDefinition metricDefinition : metricDefinitions) {
            metrics.add(metricValue(metricDefinition.label(), query(metricDefinition.query()), metricDefinition.unit()));
        }
        return new AdminMetricsResponse.ServiceMetrics(name, category, isUp(job), metrics);
    }

    private AdminMetricsResponse.ServiceMetrics minioService() {
        return new AdminMetricsResponse.ServiceMetrics(
                "MinIO",
                "Data/storage",
                isUp("minio-cluster") || isUp("minio-node") || isUp("minio-bucket"),
                List.of(
                        metricValue("Storage used", query("sum(minio_cluster_usage_total_bytes)"), "bytes"),
                        metricValue("Objects", query("sum(minio_bucket_objects_count)"), "count"),
                        metricValue("Buckets", query("count(minio_bucket_usage_object_total)"), "count"),
                        metricValue("Online disks", query("sum(minio_cluster_nodes_online_total)"), "count")
                )
        );
    }

    private MetricDefinition metric(String label, String query, String unit) {
        return new MetricDefinition(label, query, unit);
    }

    private AdminMetricsResponse.MetricValue metricValue(String label, Optional<BigDecimal> value, String unit) {
        return new AdminMetricsResponse.MetricValue(label, value.orElse(null), unit);
    }

    private boolean isUp(String job) {
        return query("up{job=\"" + job + "\"}").map(value -> value.compareTo(BigDecimal.ZERO) > 0).orElse(false);
    }

    private Optional<BigDecimal> query(String query) {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    prometheusUrl + "/api/v1/query?query={query}",
                    Map.class,
                    query
            );
            Map<?, ?> body = response.getBody();
            if (body == null || !"success".equals(body.get("status"))) {
                return Optional.empty();
            }
            Map<?, ?> data = (Map<?, ?>) body.get("data");
            List<?> result = (List<?>) data.get("result");
            if (result.isEmpty()) {
                return Optional.empty();
            }
            Map<?, ?> first = (Map<?, ?>) result.get(0);
            List<?> value = (List<?>) first.get("value");
            return Optional.of(new BigDecimal(String.valueOf(value.get(1))));
        } catch (RestClientException | ClassCastException | NullPointerException | NumberFormatException exception) {
            return Optional.empty();
        }
    }

    private record MetricDefinition(String label, String query, String unit) {
    }
}
