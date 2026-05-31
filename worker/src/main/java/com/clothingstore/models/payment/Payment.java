package com.clothingstore.models.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(
        Long id,
        Long orderId,
        String provider,
        PaymentStatus status,
        BigDecimal amount,
        String transactionRef,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}


