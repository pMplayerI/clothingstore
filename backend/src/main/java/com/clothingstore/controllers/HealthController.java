package com.clothingstore.controllers;

import com.clothingstore.services.health.GetHealthStatusUseCase;
import com.clothingstore.models.health.HealthStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final GetHealthStatusUseCase getHealthStatus;

    public HealthController(GetHealthStatusUseCase getHealthStatus) {
        this.getHealthStatus = getHealthStatus;
    }

    @GetMapping("/health")
    public HealthStatus health() {
        return getHealthStatus.execute();
    }
}
