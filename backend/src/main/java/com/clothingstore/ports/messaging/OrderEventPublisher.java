package com.clothingstore.ports.messaging;

public interface OrderEventPublisher {
    void publish(Long orderId, String orderCode);
}
