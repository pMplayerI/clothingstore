package com.clothingstore.adapters.persistence.loyalty;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyTransactionJpaRepository extends JpaRepository<LoyaltyTransactionJpaEntity, Long> {
    boolean existsByUserIdAndOrderIdAndType(Long userId, Long orderId, String type);
}
