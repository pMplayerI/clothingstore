package com.clothingstore.repositories.persistence.loyalty;

public interface LoyaltyRepository {
    int getPoints(Long userId);

    void addPoints(Long userId, Long orderId, int points);
}


