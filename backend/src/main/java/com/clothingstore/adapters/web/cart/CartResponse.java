package com.clothingstore.adapters.web.cart;

import com.clothingstore.domain.cart.Cart;
import com.clothingstore.domain.cart.CartItem;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long userId,
        List<CartItemResponse> items,
        BigDecimal total
) {
    public static CartResponse from(Cart cart) {
        return new CartResponse(cart.userId(), cart.items().stream().map(CartItemResponse::from).toList(), cart.total());
    }

    public record CartItemResponse(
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
        public static CartItemResponse from(CartItem item) {
            return new CartItemResponse(
                    item.variantId(),
                    item.productSlug(),
                    item.productName(),
                    item.imageUrl(),
                    item.size(),
                    item.color(),
                    item.unitPrice(),
                    item.quantity(),
                    item.stockQuantity()
            );
        }
    }
}
