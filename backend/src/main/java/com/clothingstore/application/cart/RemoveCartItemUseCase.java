package com.clothingstore.application.cart;

import com.clothingstore.domain.cart.Cart;
import com.clothingstore.domain.cart.CartItem;
import com.clothingstore.ports.cache.CartCache;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RemoveCartItemUseCase {

    private final CartCache cartCache;

    public RemoveCartItemUseCase(CartCache cartCache) {
        this.cartCache = cartCache;
    }

    public Cart execute(Long userId, Long variantId) {
        List<CartItem> items = cartCache.get(userId).orElseGet(() -> Cart.empty(userId)).items().stream()
                .filter(item -> !item.variantId().equals(variantId))
                .toList();
        Cart cart = CartCalculator.total(userId, items);
        cartCache.put(cart);
        return cart;
    }
}
