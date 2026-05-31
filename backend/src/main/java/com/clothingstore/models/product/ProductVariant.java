package com.clothingstore.models.product;

import java.math.BigDecimal;

public record ProductVariant(
        Long id,
        String size,
        String color,
        String sku,
        BigDecimal price,
        int stockQuantity,
        String status
) {
}
