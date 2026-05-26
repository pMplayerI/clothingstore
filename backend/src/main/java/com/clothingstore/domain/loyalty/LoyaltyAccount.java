package com.clothingstore.domain.loyalty;

import java.time.LocalDateTime;

public record LoyaltyAccount(
        Long userId,
        int points,
        LocalDateTime updatedAt
) {
}
