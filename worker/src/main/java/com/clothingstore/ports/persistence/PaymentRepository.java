package com.clothingstore.ports.persistence;

import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.payment.PaymentStatus;

import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);

    Optional<Payment> findByOrderId(Long orderId);

    void updateStatus(Long orderId, PaymentStatus status, String transactionRef);
}
