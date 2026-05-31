package com.clothingstore.services.cart;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;
import com.clothingstore.repositories.cache.CartCache;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UpdateCartItemUseCase {

    private final CartCache cartCache;

    public UpdateCartItemUseCase(CartCache cartCache) {
        this.cartCache = cartCache;
    }

    public Cart execute(Long userId, Long variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Cart cart = cartCache.get(userId).orElseGet(() -> Cart.empty(userId));
        List<CartItem> items = cart.items().stream()
                .map(item -> update(item, variantId, quantity))
                .toList();
        Cart nextCart = CartCalculator.total(userId, items);
        cartCache.put(nextCart);
        return nextCart;
    }

    private CartItem update(CartItem item, Long variantId, int quantity) {
        if (!item.variantId().equals(variantId)) {
            return item;
        }
        if (quantity > item.stockQuantity()) {
            throw new IllegalArgumentException("Quantity exceeds stock");
        }
        return new CartItem(
                item.variantId(),
                item.productSlug(),
                item.productName(),
                item.imageUrl(),
                item.size(),
                item.color(),
                item.unitPrice(),
                quantity,
                item.stockQuantity()
        );
    }
}
