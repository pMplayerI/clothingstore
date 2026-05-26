package com.clothingstore.adapters.payment;

import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.payment.PaymentStatus;
import com.clothingstore.ports.payment.PaymentProvider;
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
