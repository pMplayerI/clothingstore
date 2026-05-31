package com.clothingstore.services.cart;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;
import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AddCartItemUseCase {

    private final CartCache cartCache;
    private final ProductRepository productRepository;

    public AddCartItemUseCase(CartCache cartCache, ProductRepository productRepository) {
        this.cartCache = cartCache;
        this.productRepository = productRepository;
    }

    public Cart execute(Long userId, String productSlug, Long variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Product product = productRepository.findBySlug(productSlug).orElseThrow();
        ProductVariant variant = product.variants().stream()
                .filter(item -> item.id().equals(variantId) && "ACTIVE".equals(item.status()))
                .findFirst()
                .orElseThrow();
        if (quantity > variant.stockQuantity()) {
            throw new IllegalArgumentException("Quantity exceeds stock");
        }

        Cart cart = cartCache.get(userId).orElseGet(() -> Cart.empty(userId));
        List<CartItem> items = new ArrayList<>(cart.items().stream()
                .filter(item -> !item.variantId().equals(variantId))
                .toList());
        int existingQuantity = cart.items().stream()
                .filter(item -> item.variantId().equals(variantId))
                .mapToInt(CartItem::quantity)
                .findFirst()
                .orElse(0);
        int nextQuantity = existingQuantity + quantity;
        if (nextQuantity > variant.stockQuantity()) {
            throw new IllegalArgumentException("Quantity exceeds stock");
        }

        String imageUrl = product.media().stream()
                .findFirst()
                .map(ProductMedia::url)
                .orElse("");
        items.add(new CartItem(
                variant.id(),
                product.slug(),
                product.name(),
                imageUrl,
                variant.size(),
                variant.color(),
                variant.price(),
                nextQuantity,
                variant.stockQuantity()
        ));

        Cart nextCart = CartCalculator.total(userId, items);
        cartCache.put(nextCart);
        return nextCart;
    }
}
