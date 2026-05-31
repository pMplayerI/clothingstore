package com.clothingstore.services.cart;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.repositories.cache.CartCache;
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
