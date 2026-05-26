package com.clothingstore.domain.cart;

import java.math.BigDecimal;

public record CartItem(
        Long variantId,
        String productSlug,
        String productName,
        String imageUrl,
        String size,
        String color,
        BigDecimal unitPrice,
        int quantity,
        int stockQuantity
) {
}
