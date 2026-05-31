package com.clothingstore.repositories.messaging;

public interface OrderEventPublisher {
    void publish(Long orderId, String orderCode);
}
