package com.clothingstore.ports.cache;

import com.clothingstore.domain.cart.Cart;

import java.util.Optional;

public interface CartCache {
    Optional<Cart> get(Long userId);

    void put(Cart cart);

    void delete(Long userId);
}
