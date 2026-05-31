package com.clothingstore.services.cart;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;

import java.math.BigDecimal;
import java.util.List;

final class CartCalculator {

    private CartCalculator() {
    }

    static Cart total(Long userId, List<CartItem> items) {
        BigDecimal total = items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Cart(userId, items, total);
    }
}
