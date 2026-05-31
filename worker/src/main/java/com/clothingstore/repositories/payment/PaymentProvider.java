package com.clothingstore.repositories.payment;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;

public interface PaymentProvider {
    String provider();

    PaymentStatus charge(Order order, Payment payment);
}


