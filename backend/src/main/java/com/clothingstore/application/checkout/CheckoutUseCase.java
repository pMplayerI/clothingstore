package com.clothingstore.application.checkout;

import com.clothingstore.domain.cart.Cart;
import com.clothingstore.domain.cart.CartItem;
import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.order.OrderItem;
import com.clothingstore.domain.order.OrderStatus;
import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.payment.PaymentStatus;
import com.clothingstore.domain.product.Product;
import com.clothingstore.domain.product.ProductVariant;
import com.clothingstore.ports.cache.CartCache;
import com.clothingstore.ports.messaging.OrderEventPublisher;
import com.clothingstore.ports.persistence.OrderRepository;
import com.clothingstore.ports.persistence.PaymentRepository;
import com.clothingstore.ports.persistence.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        List<OrderItem> items = cart.items().stream().map(this::toOrderItem).toList();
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

    private OrderItem toOrderItem(CartItem item) {
        Product product = productRepository.findBySlug(item.productSlug()).orElseThrow();
        ProductVariant variant = product.variants().stream()
                .filter(candidate -> candidate.id().equals(item.variantId()))
                .findFirst()
                .orElseThrow();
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
