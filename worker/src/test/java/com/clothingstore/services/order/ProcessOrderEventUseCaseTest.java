package com.clothingstore.services.order;

import com.clothingstore.models.notification.Notification;
import com.clothingstore.models.notification.NotificationType;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderItem;
import com.clothingstore.models.order.OrderStatus;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.notification.NotificationSender;
import com.clothingstore.repositories.payment.PaymentProvider;
import com.clothingstore.repositories.persistence.inventory.InventoryRepository;
import com.clothingstore.repositories.persistence.loyalty.LoyaltyRepository;
import com.clothingstore.repositories.persistence.notification.NotificationRepository;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessOrderEventUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private PaymentProvider paymentProvider;

    @Mock
    private CatalogCache catalogCache;

    @Mock
    private LoyaltyRepository loyaltyRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private UserRepository userRepository;

    private ProcessOrderEventUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessOrderEventUseCase(
                orderRepository,
                paymentRepository,
                inventoryRepository,
                paymentProvider,
                catalogCache,
                loyaltyRepository,
                notificationRepository,
                notificationSender,
                userRepository
        );
    }

    @Test
    void executeCompletesOrderWhenStockAndPaymentSucceed() {
        Order order = order();
        Payment payment = payment(PaymentStatus.PENDING);
        User user = new User(7L, "buyer@example.com", "hash", "Buyer", UserRole.USER, "ACTIVE");
        Notification sentNotification = new Notification(
                99L,
                order.id(),
                order.userId(),
                NotificationType.ORDER_CONFIRMATION,
                null,
                user.email(),
                "subject",
                "body",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(orderRepository.findById(order.id())).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(order.id())).thenReturn(Optional.of(payment));
        when(inventoryRepository.hasStock(101L, 2)).thenReturn(true);
        when(inventoryRepository.deductStock(order.id(), 101L, 2)).thenReturn(true);
        when(paymentProvider.charge(order, payment)).thenReturn(PaymentStatus.SUCCESS);
        when(paymentProvider.provider()).thenReturn("COD");
        when(notificationRepository.exists(order.id(), NotificationType.ORDER_CONFIRMATION)).thenReturn(false);
        when(userRepository.findById(order.userId())).thenReturn(Optional.of(user));
        when(notificationSender.send(any(Notification.class))).thenReturn(sentNotification);

        useCase.execute(order.id());

        verify(inventoryRepository).deductStock(order.id(), 101L, 2);
        verify(catalogCache).evictAfterStockChange(List.of("shirt"));
        verify(paymentRepository).updateStatus(order.id(), PaymentStatus.SUCCESS, "COD-ORD-1");
        verify(orderRepository).updateStatus(order.id(), OrderStatus.PAID);
        verify(loyaltyRepository).addPoints(order.userId(), order.id(), 5);
        verify(notificationRepository).saveIfAbsent(sentNotification);
    }

    @Test
    void executeFailsPaymentAndOrderWhenStockIsUnavailable() {
        Order order = order();
        Payment payment = payment(PaymentStatus.PENDING);

        when(orderRepository.findById(order.id())).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(order.id())).thenReturn(Optional.of(payment));
        when(inventoryRepository.hasStock(101L, 2)).thenReturn(false);

        useCase.execute(order.id());

        verify(paymentRepository).updateStatus(order.id(), PaymentStatus.FAILED, null);
        verify(orderRepository).updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
        verify(inventoryRepository, never()).deductStock(any(), any(), any(Integer.class));
        verifyNoInteractions(paymentProvider, catalogCache, loyaltyRepository, notificationRepository, notificationSender, userRepository);
    }

    @Test
    void executeReturnsStockWhenPaymentIsDeclined() {
        Order order = order();
        Payment payment = payment(PaymentStatus.PENDING);

        when(orderRepository.findById(order.id())).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(order.id())).thenReturn(Optional.of(payment));
        when(inventoryRepository.hasStock(101L, 2)).thenReturn(true);
        when(inventoryRepository.deductStock(order.id(), 101L, 2)).thenReturn(true);
        when(paymentProvider.charge(order, payment)).thenReturn(PaymentStatus.FAILED);

        useCase.execute(order.id());

        verify(inventoryRepository).restoreStock(order.id(), 101L, 2);
        verify(orderRepository).updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
        verifyNoInteractions(loyaltyRepository, notificationRepository, notificationSender);
    }

    @Test
    void executeSkipsAlreadyProcessedPaymentsToKeepOrderEventsIdempotent() {
        Order order = order();
        Payment payment = payment(PaymentStatus.SUCCESS);

        when(orderRepository.findById(order.id())).thenReturn(Optional.of(order));
        when(paymentRepository.findByOrderId(order.id())).thenReturn(Optional.of(payment));

        useCase.execute(order.id());

        verifyNoInteractions(inventoryRepository, paymentProvider, catalogCache, loyaltyRepository, notificationRepository, notificationSender, userRepository);
        verify(paymentRepository, never()).updateStatus(any(), any(), any());
        verify(orderRepository, never()).updateStatus(any(), any());
    }

    private Order order() {
        return new Order(
                1L,
                "ORD-1",
                7L,
                OrderStatus.PENDING_PAYMENT,
                BigDecimal.valueOf(50000),
                BigDecimal.valueOf(50000),
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of(new OrderItem(
                        10L,
                        101L,
                        "shirt",
                        "Shirt",
                        "M",
                        "Black",
                        BigDecimal.valueOf(25000),
                        2,
                        BigDecimal.valueOf(50000)
                ))
        );
    }

    private Payment payment(PaymentStatus status) {
        return new Payment(
                2L,
                1L,
                "COD",
                status,
                BigDecimal.valueOf(50000),
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }
}
