package com.clothingstore.models.loyalty;

import java.time.LocalDateTime;

public record LoyaltyTransaction(
        Long id,
        Long userId,
        Long orderId,
        int points,
        String type,
        LocalDateTime createdAt
) {
}


