package com.clothingstore.repositories.payment;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.repositories.payment.PaymentProvider;
import org.springframework.stereotype.Component;

@Component
public class CodPaymentProvider implements PaymentProvider {

    @Override
    public String provider() {
        return "COD";
    }

    @Override
    public PaymentStatus charge(Order order, Payment payment) {
        return PaymentStatus.SUCCESS;
    }
}


