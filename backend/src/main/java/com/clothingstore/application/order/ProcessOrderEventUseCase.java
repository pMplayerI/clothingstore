package com.clothingstore.application.order;

import com.clothingstore.domain.notification.Notification;
import com.clothingstore.domain.notification.NotificationStatus;
import com.clothingstore.domain.notification.NotificationType;
import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.order.OrderStatus;
import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.payment.PaymentStatus;
import com.clothingstore.domain.user.User;
import com.clothingstore.ports.cache.CatalogCache;
import com.clothingstore.ports.notification.NotificationSender;
import com.clothingstore.ports.payment.PaymentProvider;
import com.clothingstore.ports.persistence.InventoryRepository;
import com.clothingstore.ports.persistence.LoyaltyRepository;
import com.clothingstore.ports.persistence.NotificationRepository;
import com.clothingstore.ports.persistence.OrderRepository;
import com.clothingstore.ports.persistence.PaymentRepository;
import com.clothingstore.ports.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ProcessOrderEventUseCase {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final InventoryRepository inventoryRepository;
    private final PaymentProvider paymentProvider;
    private final CatalogCache catalogCache;
    private final LoyaltyRepository loyaltyRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationSender notificationSender;
    private final UserRepository userRepository;

    public ProcessOrderEventUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            InventoryRepository inventoryRepository,
            PaymentProvider paymentProvider,
            CatalogCache catalogCache,
            LoyaltyRepository loyaltyRepository,
            NotificationRepository notificationRepository,
            NotificationSender notificationSender,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.inventoryRepository = inventoryRepository;
        this.paymentProvider = paymentProvider;
        this.catalogCache = catalogCache;
        this.loyaltyRepository = loyaltyRepository;
        this.notificationRepository = notificationRepository;
        this.notificationSender = notificationSender;
        this.userRepository = userRepository;
    }

    @Transactional
    public void execute(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        Payment payment = paymentRepository.findByOrderId(orderId).orElseThrow();
        if (payment.status() != PaymentStatus.PENDING) {
            return;
        }

        boolean stockAvailable = order.items().stream()
                .allMatch(item -> inventoryRepository.hasStock(item.variantId(), item.quantity()));
        if (!stockAvailable) {
            paymentRepository.updateStatus(order.id(), PaymentStatus.FAILED, null);
            orderRepository.updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
            return;
        }

        boolean stockDeducted = order.items().stream()
                .allMatch(item -> inventoryRepository.deductStock(order.id(), item.variantId(), item.quantity()));
        if (!stockDeducted) {
            throw new IllegalStateException("Cannot deduct order stock");
        }
        catalogCache.evictAll();

        PaymentStatus paymentStatus = paymentProvider.charge(order, payment);
        if (paymentStatus != PaymentStatus.SUCCESS) {
            paymentRepository.updateStatus(order.id(), PaymentStatus.FAILED, null);
            orderRepository.updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
            return;
        }

        paymentRepository.updateStatus(order.id(), PaymentStatus.SUCCESS, paymentProvider.provider() + "-" + order.orderCode());
        orderRepository.updateStatus(order.id(), OrderStatus.PAID);
        loyaltyRepository.addPoints(order.userId(), order.id(), loyaltyPoints(order));
        sendConfirmation(order);
    }

    private int loyaltyPoints(Order order) {
        return order.total().divideToIntegralValue(BigDecimal.valueOf(10000)).intValue();
    }

    private void sendConfirmation(Order order) {
        if (notificationRepository.exists(order.id(), NotificationType.ORDER_CONFIRMATION)) {
            return;
        }
        User user = userRepository.findById(order.userId()).orElseThrow();
        Notification sent = notificationSender.send(new Notification(
                null,
                order.id(),
                order.userId(),
                NotificationType.ORDER_CONFIRMATION,
                NotificationStatus.PENDING,
                user.email(),
                "Order " + order.orderCode() + " confirmed",
                "Your order " + order.orderCode() + " has been confirmed.",
                LocalDateTime.now(),
                null
        ));
        notificationRepository.saveIfAbsent(sent);
    }
}
