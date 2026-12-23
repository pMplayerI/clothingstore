package com.clothingstore.services.order;

import com.clothingstore.models.order.Order;
import com.clothingstore.repositories.messaging.OrderEventPublisher;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Safety net for order events lost between the commit and Kafka (broker down, process killed).
 * Sending an event twice is harmless: the worker skips an order whose payment is no longer pending.
 */
@Service
public class RepublishPendingOrdersUseCase {

    private static final Duration GIVE_UP_AFTER = Duration.ofHours(24);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final Duration pendingFor;

    public RepublishPendingOrdersUseCase(
            OrderRepository orderRepository,
            OrderEventPublisher orderEventPublisher,
            @Value("${app.orders.republish-after:60s}") Duration pendingFor
    ) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
        this.pendingFor = pendingFor;
    }

    @Scheduled(fixedDelayString = "${app.orders.republish-every:30s}")
    @Transactional(readOnly = true)
    public int execute() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> stuck = orderRepository.findPendingCreatedBetween(now.minus(GIVE_UP_AFTER), now.minus(pendingFor));
        stuck.forEach(order -> orderEventPublisher.publish(order.id(), order.orderCode()));
        return stuck.size();
    }
}
