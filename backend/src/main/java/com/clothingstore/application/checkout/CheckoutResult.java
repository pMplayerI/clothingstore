package com.clothingstore.application.checkout;

import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.payment.Payment;

public record CheckoutResult(Order order, Payment payment) {
}
