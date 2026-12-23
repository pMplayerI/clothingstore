package com.clothingstore.services.order;

import com.clothingstore.models.notification.Notification;
import com.clothingstore.models.notification.NotificationStatus;
import com.clothingstore.models.notification.NotificationType;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderItem;
import com.clothingstore.models.order.OrderStatus;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.models.user.User;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.notification.NotificationSender;
import com.clothingstore.repositories.payment.PaymentProvider;
import com.clothingstore.repositories.persistence.inventory.InventoryRepository;
import com.clothingstore.repositories.persistence.loyalty.LoyaltyRepository;
import com.clothingstore.repositories.persistence.notification.NotificationRepository;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
        evictCatalogAfterCommit(order);

        PaymentStatus paymentStatus = paymentProvider.charge(order, payment);
        if (paymentStatus != PaymentStatus.SUCCESS) {
            order.items().forEach(item -> inventoryRepository.restoreStock(order.id(), item.variantId(), item.quantity()));
            paymentRepository.updateStatus(order.id(), PaymentStatus.FAILED, null);
            orderRepository.updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
            return;
        }

        paymentRepository.updateStatus(order.id(), PaymentStatus.SUCCESS, paymentProvider.provider() + "-" + order.orderCode());
        orderRepository.updateStatus(order.id(), OrderStatus.PAID);
        loyaltyRepository.addPoints(order.userId(), order.id(), loyaltyPoints(order));
        sendConfirmation(order);
    }

    /** Evicting before the commit would let a visitor put the old stock straight back into the cache. */
    private void evictCatalogAfterCommit(Order order) {
        List<String> slugs = order.items().stream().map(OrderItem::productSlug).toList();
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            catalogCache.evictAfterStockChange(slugs);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                catalogCache.evictAfterStockChange(slugs);
            }
        });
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


