package com.clothingstore.repositories.cache;

import com.clothingstore.models.cart.Cart;

import java.util.Optional;

public interface CartCache {
    Optional<Cart> get(Long userId);

    void put(Cart cart);

    void delete(Long userId);

    void deleteContainingProduct(String productSlug, java.util.Set<Long> variantIds);
}
