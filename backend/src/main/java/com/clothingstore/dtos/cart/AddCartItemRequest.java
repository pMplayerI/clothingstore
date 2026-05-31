package com.clothingstore.dtos.cart;

public record AddCartItemRequest(
        String productSlug,
        Long variantId,
        int quantity
) {
}
