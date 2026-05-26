package com.clothingstore.adapters.persistence.inventory;

import com.clothingstore.domain.inventory.InventoryTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryTransactionJpaRepository extends JpaRepository<InventoryTransactionJpaEntity, Long> {
    boolean existsByOrderIdAndVariantIdAndType(Long orderId, Long variantId, InventoryTransactionType type);
}
