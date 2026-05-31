package com.clothingstore.services.health;

import com.clothingstore.models.health.HealthStatus;
import org.springframework.stereotype.Service;

@Service
public class GetHealthStatusUseCase {

    public HealthStatus execute() {
        return new HealthStatus("clothingstore-backend", "UP");
    }
}
