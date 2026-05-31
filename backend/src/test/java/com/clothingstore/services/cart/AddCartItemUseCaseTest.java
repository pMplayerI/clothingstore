package com.clothingstore.services.cart;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;
import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductCategory;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddCartItemUseCaseTest {

    private final CartCache cartCache = mock(CartCache.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final AddCartItemUseCase useCase = new AddCartItemUseCase(cartCache, productRepository);

    @Test
    void rejectsNonPositiveQuantityBeforeTouchingCache() {
        assertThatThrownBy(() -> useCase.execute(1L, "ao-khoac", 10L, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be positive");
    }

    @Test
    void rejectsQuantityGreaterThanAvailableStock() {
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.of(productWithActiveVariant(3)));

        assertThatThrownBy(() -> useCase.execute(1L, "ao-khoac", 10L, 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity exceeds stock");
    }

    @Test
    void addsValidItemAndPersistsCartSnapshot() {
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.of(productWithActiveVariant(5)));
        when(cartCache.get(1L)).thenReturn(Optional.empty());

        Cart cart = useCase.execute(1L, "ao-khoac", 10L, 2);

        assertThat(cart.userId()).isEqualTo(1L);
        assertThat(cart.total()).isEqualByComparingTo("200000");
        assertThat(cart.items()).hasSize(1);
        CartItem item = cart.items().get(0);
        assertThat(item.variantId()).isEqualTo(10L);
        assertThat(item.quantity()).isEqualTo(2);
        assertThat(item.stockQuantity()).isEqualTo(5);
        verify(cartCache).put(cart);
    }

    private Product productWithActiveVariant(int stockQuantity) {
        return new Product(
                1L,
                "Áo khoác",
                "ao-khoac",
                "Mô tả",
                ProductCategory.JACKET,
                new BigDecimal("100000"),
                "ACTIVE",
                List.of(new ProductVariant(10L, "M", "Đen", "SKU-1", new BigDecimal("100000"), stockQuantity, "ACTIVE")),
                List.of(new ProductMedia(1L, "products/a.jpg", "http://cdn/a.jpg", "Áo khoác", 1))
        );
    }
}
