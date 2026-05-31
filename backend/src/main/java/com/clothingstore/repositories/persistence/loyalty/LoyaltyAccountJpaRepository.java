package com.clothingstore.repositories.persistence.loyalty;


import com.clothingstore.models.loyalty.LoyaltyAccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyAccountJpaRepository extends JpaRepository<LoyaltyAccountJpaEntity, Long> {
}
