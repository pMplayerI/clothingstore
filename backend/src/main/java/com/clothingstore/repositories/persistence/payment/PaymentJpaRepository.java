package com.clothingstore.repositories.persistence.payment;


import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, Long> {
    Optional<PaymentJpaEntity> findByOrderId(Long orderId);
}
