package com.clothingstore.ports.persistence;

public interface LoyaltyRepository {
    int getPoints(Long userId);

    void addPoints(Long userId, Long orderId, int points);
}
