package com.clothingstore.services.checkout;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductCategory;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.messaging.OrderEventPublisher;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.junit.jupiter.api.Test;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckoutUseCaseTest {

    private final CartCache cartCache = mock(CartCache.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final PaymentRepository paymentRepository = mock(PaymentRepository.class);
    private final OrderEventPublisher orderEventPublisher = mock(OrderEventPublisher.class);
    private final CheckoutUseCase useCase = new CheckoutUseCase(
            cartCache,
            productRepository,
            orderRepository,
            paymentRepository,
            orderEventPublisher
    );

    @Test
    void rejectsEmptyCartWithoutCreatingOrder() {
        when(cartCache.get(1L)).thenReturn(Optional.of(Cart.empty(1L)));

        assertThatThrownBy(() -> useCase.execute(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cart is empty");

        verify(orderRepository, never()).save(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void deletesStaleCartWhenProductIsUnavailable() {
        when(cartCache.get(1L)).thenReturn(Optional.of(cartWithOneItem(1)));
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product is unavailable");

        verify(cartCache).delete(1L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createsOrderPaymentClearsCartAndPublishesEvent() {
        when(cartCache.get(1L)).thenReturn(Optional.of(cartWithOneItem(2)));
        when(cartCache.delete(1L)).thenReturn(true);
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.of(productWithVariant(5)));
        when(orderRepository.save(any())).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            return new Order(99L, order.orderCode(), order.userId(), order.status(), order.subtotal(), order.total(), order.createdAt(), order.updatedAt(), order.items());
        });
        when(paymentRepository.save(any())).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            return new Payment(77L, payment.orderId(), payment.provider(), payment.status(), payment.amount(), payment.transactionRef(), payment.createdAt(), payment.updatedAt());
        });

        CheckoutResult result = useCase.execute(1L);

        assertThat(result.order().id()).isEqualTo(99L);
        assertThat(result.order().total()).isEqualByComparingTo("200000");
        assertThat(result.payment().orderId()).isEqualTo(99L);
        assertThat(result.payment().provider()).isEqualTo("COD");
        assertThat(result.payment().status()).isEqualTo(PaymentStatus.PENDING);
        verify(cartCache).delete(1L);
        verify(orderEventPublisher).publish(99L, result.order().orderCode());
    }

    @Test
    void createsNoOrderWhenAnotherCheckoutAlreadyTookTheCart() {
        when(cartCache.get(1L)).thenReturn(Optional.of(cartWithOneItem(1)));
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.of(productWithVariant(5)));
        when(cartCache.delete(1L)).thenReturn(false);

        assertThatThrownBy(() -> useCase.execute(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cart has already been checked out");

        verify(orderRepository, never()).save(any());
        verify(orderEventPublisher, never()).publish(any(), any());
    }

    @Test
    void givesTheCartBackWhenTheOrderIsRolledBack() {
        Cart cart = cartWithOneItem(1);
        when(cartCache.get(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findBySlug("ao-khoac")).thenReturn(Optional.of(productWithVariant(5)));
        when(cartCache.delete(1L)).thenReturn(true);
        when(orderRepository.save(any())).thenThrow(new IllegalStateException("database is down"));
        TransactionSynchronizationManager.initSynchronization();
        try {
            assertThatThrownBy(() -> useCase.execute(1L)).isInstanceOf(IllegalStateException.class);
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(synchronization -> synchronization.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }

        verify(cartCache).put(cart);
    }

    private Cart cartWithOneItem(int quantity) {
        return new Cart(1L, List.of(new CartItem(
                10L,
                "ao-khoac",
                "Áo khoác",
                "http://cdn/a.jpg",
                "M",
                "Đen",
                new BigDecimal("100000"),
                quantity,
                5
        )), new BigDecimal("100000").multiply(BigDecimal.valueOf(quantity)));
    }

    private Product productWithVariant(int stockQuantity) {
        return new Product(
                1L,
                "Áo khoác",
                "ao-khoac",
                "Mô tả",
                ProductCategory.JACKET,
                new BigDecimal("100000"),
                "ACTIVE",
                List.of(new ProductVariant(10L, "M", "Đen", "SKU-1", new BigDecimal("100000"), stockQuantity, "ACTIVE")),
                List.of()
        );
    }
}
