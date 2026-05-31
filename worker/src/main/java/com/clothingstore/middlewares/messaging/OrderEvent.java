package com.clothingstore.middlewares.messaging;

public record OrderEvent(
        Long orderId,
        String orderCode
) {
}


