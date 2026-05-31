package com.clothingstore.repositories.messaging;

public record OrderEvent(
        Long orderId,
        String orderCode
) {
}
