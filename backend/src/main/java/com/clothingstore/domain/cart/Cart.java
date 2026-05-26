package com.clothingstore.domain.cart;

import java.math.BigDecimal;
import java.util.List;

public record Cart(
        Long userId,
        List<CartItem> items,
        BigDecimal total
) {
    public static Cart empty(Long userId) {
        return new Cart(userId, List.of(), BigDecimal.ZERO);
    }
}
