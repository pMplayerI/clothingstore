package com.clothingstore.controllers.admin.metrics;

import com.clothingstore.dtos.admin.metrics.AdminMetricsResponse;
import com.clothingstore.services.admin.metrics.AdminMetricsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/metrics")
public class AdminMetricsController {

    private final AdminMetricsService adminMetricsService;

    public AdminMetricsController(AdminMetricsService adminMetricsService) {
        this.adminMetricsService = adminMetricsService;
    }

    @GetMapping
    public AdminMetricsResponse metrics() {
        return adminMetricsService.metrics();
    }
}
