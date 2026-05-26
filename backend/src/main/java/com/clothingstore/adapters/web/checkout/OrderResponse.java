package com.clothingstore.adapters.web.checkout;

import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.order.OrderItem;
import com.clothingstore.domain.payment.Payment;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderCode,
        Long userId,
        String status,
        BigDecimal subtotal,
        BigDecimal total,
        List<OrderItemResponse> items,
        PaymentResponse payment
) {
    public static OrderResponse from(Order order, Payment payment) {
        return new OrderResponse(
                order.id(),
                order.orderCode(),
                order.userId(),
                order.status().name(),
                order.subtotal(),
                order.total(),
                order.items().stream().map(OrderItemResponse::from).toList(),
                PaymentResponse.from(payment)
        );
    }

    public record OrderItemResponse(
            Long id,
            Long variantId,
            String productSlug,
            String productName,
            String size,
            String color,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal
    ) {
        public static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(item.id(), item.variantId(), item.productSlug(), item.productName(), item.size(), item.color(), item.unitPrice(), item.quantity(), item.lineTotal());
        }
    }

    public record PaymentResponse(
            Long id,
            String provider,
            String status,
            BigDecimal amount,
            String transactionRef
    ) {
        public static PaymentResponse from(Payment payment) {
            return new PaymentResponse(payment.id(), payment.provider(), payment.status().name(), payment.amount(), payment.transactionRef());
        }
    }
}
