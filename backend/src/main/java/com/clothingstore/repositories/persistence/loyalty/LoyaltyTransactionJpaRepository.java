package com.clothingstore.repositories.persistence.loyalty;


import com.clothingstore.models.loyalty.LoyaltyTransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyTransactionJpaRepository extends JpaRepository<LoyaltyTransactionJpaEntity, Long> {
    boolean existsByUserIdAndOrderIdAndType(Long userId, Long orderId, String type);
}
