package com.clothingstore.repositories.cache;

import com.clothingstore.models.cart.Cart;

import java.util.Optional;

public interface CartCache {
    Optional<Cart> get(Long userId);

    void put(Cart cart);

    /** Returns true only for the caller that actually removed the cart. */
    boolean delete(Long userId);

    void deleteContainingProduct(String productSlug, java.util.Set<Long> variantIds);
}
