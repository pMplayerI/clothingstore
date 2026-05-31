package com.clothingstore.services.checkout;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.payment.Payment;

public record CheckoutResult(Order order, Payment payment) {
}
