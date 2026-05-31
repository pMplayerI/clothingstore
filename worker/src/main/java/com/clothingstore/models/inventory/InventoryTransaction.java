package com.clothingstore.models.inventory;

import java.time.LocalDateTime;

public record InventoryTransaction(
        Long id,
        Long orderId,
        Long variantId,
        InventoryTransactionType type,
        int quantity,
        InventoryTransactionStatus status,
        LocalDateTime createdAt
) {
}


