package com.clothingstore.adapters.web.cart;

public record AddCartItemRequest(
        String productSlug,
        Long variantId,
        int quantity
) {
}
