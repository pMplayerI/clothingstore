package com.clothingstore.application.health;

import com.clothingstore.domain.health.HealthStatus;
import org.springframework.stereotype.Service;

@Service
public class GetHealthStatusUseCase {

    public HealthStatus execute() {
        return new HealthStatus("clothingstore-backend", "UP");
    }
}
