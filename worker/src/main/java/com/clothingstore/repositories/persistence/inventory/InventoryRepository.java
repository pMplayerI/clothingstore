package com.clothingstore.repositories.persistence.inventory;

public interface InventoryRepository {
    boolean hasStock(Long variantId, int quantity);

    boolean deductStock(Long orderId, Long variantId, int quantity);
}


