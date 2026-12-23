package com.clothingstore.services.checkout;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.models.cart.CartItem;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderItem;
import com.clothingstore.models.order.OrderStatus;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.messaging.OrderEventPublisher;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CheckoutUseCase {

    private final CartCache cartCache;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderEventPublisher orderEventPublisher;

    public CheckoutUseCase(
            CartCache cartCache,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            OrderEventPublisher orderEventPublisher
    ) {
        this.cartCache = cartCache;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public CheckoutResult execute(Long userId) {
        Cart cart = cartCache.get(userId).orElseGet(() -> Cart.empty(userId));
        if (cart.items().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        LocalDateTime now = LocalDateTime.now();
        List<OrderItem> items;
        try {
            items = cart.items().stream().map(this::toOrderItem).toList();
        } catch (IllegalArgumentException exception) {
            cartCache.delete(userId);
            throw exception;
        }
        // Deleting the cart is atomic, so of two simultaneous checkouts only one goes on to create an order.
        if (!cartCache.delete(userId)) {
            throw new IllegalArgumentException("Cart has already been checked out");
        }
        restoreCartOnRollback(cart);
        BigDecimal total = items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Order order = orderRepository.save(new Order(
                null,
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                userId,
                OrderStatus.PENDING_PAYMENT,
                total,
                total,
                now,
                now,
                items
        ));
        Payment payment = paymentRepository.save(new Payment(
                null,
                order.id(),
                "COD",
                PaymentStatus.PENDING,
                order.total(),
                null,
                now,
                now
        ));
        orderEventPublisher.publish(order.id(), order.orderCode());
        return new CheckoutResult(order, payment);
    }

    private void restoreCartOnRollback(Cart cart) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    cartCache.put(cart);
                }
            }
        });
    }

    private OrderItem toOrderItem(CartItem item) {
        Product product = productRepository.findBySlug(item.productSlug())
                .orElseThrow(() -> new IllegalArgumentException("Product is unavailable"));
        ProductVariant variant = product.variants().stream()
                .filter(candidate -> candidate.id().equals(item.variantId()) && "ACTIVE".equals(candidate.status()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product variant is unavailable"));
        if (item.quantity() > variant.stockQuantity()) {
            throw new IllegalArgumentException("Quantity exceeds stock");
        }
        return new OrderItem(
                null,
                variant.id(),
                product.slug(),
                product.name(),
                variant.size(),
                variant.color(),
                variant.price(),
                item.quantity(),
                variant.price().multiply(java.math.BigDecimal.valueOf(item.quantity()))
        );
    }
}
