package com.clothingstore.models.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record Order(
        Long id,
        String orderCode,
        Long userId,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<OrderItem> items
) {
}


