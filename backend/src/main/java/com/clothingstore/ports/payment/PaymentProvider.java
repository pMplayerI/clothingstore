package com.clothingstore.ports.payment;

import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.payment.PaymentStatus;

public interface PaymentProvider {
    String provider();

    PaymentStatus charge(Order order, Payment payment);
}
