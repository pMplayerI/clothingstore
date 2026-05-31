package com.clothingstore.adapters.messaging;

public record OrderEvent(
        Long orderId,
        String orderCode
) {
}
