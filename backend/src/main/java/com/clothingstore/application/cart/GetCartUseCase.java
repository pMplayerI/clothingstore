package com.clothingstore.application.cart;

import com.clothingstore.domain.cart.Cart;
import com.clothingstore.ports.cache.CartCache;
import org.springframework.stereotype.Service;

@Service
public class GetCartUseCase {

    private final CartCache cartCache;

    public GetCartUseCase(CartCache cartCache) {
        this.cartCache = cartCache;
    }

    public Cart execute(Long userId) {
        return cartCache.get(userId).orElseGet(() -> Cart.empty(userId));
    }
}
