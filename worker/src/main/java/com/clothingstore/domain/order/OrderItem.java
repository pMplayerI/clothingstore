package com.clothingstore.domain.order;

import java.math.BigDecimal;

public record OrderItem(
        Long id,
        Long variantId,
        String productSlug,
        String productName,
        String size,
        String color,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}
