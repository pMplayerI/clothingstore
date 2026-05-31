package com.clothingstore.repositories.persistence.payment;

import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;

import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);

    Optional<Payment> findByOrderId(Long orderId);

    void updateStatus(Long orderId, PaymentStatus status, String transactionRef);
}


