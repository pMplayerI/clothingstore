package com.clothingstore.repositories.persistence.payment;


import com.clothingstore.models.payment.PaymentJpaEntity;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PaymentJpaRepository paymentJpaRepository;

    public PaymentRepositoryImpl(PaymentJpaRepository paymentJpaRepository) {
        this.paymentJpaRepository = paymentJpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        return toDomain(paymentJpaRepository.save(toEntity(payment)));
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        return paymentJpaRepository.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public void updateStatus(Long orderId, PaymentStatus status, String transactionRef) {
        PaymentJpaEntity entity = paymentJpaRepository.findByOrderId(orderId).orElseThrow();
        entity.setStatus(status);
        entity.setTransactionRef(transactionRef);
        entity.setUpdatedAt(LocalDateTime.now());
        paymentJpaRepository.save(entity);
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        return new Payment(
                entity.getId(),
                entity.getOrderId(),
                entity.getProvider(),
                entity.getStatus(),
                entity.getAmount(),
                entity.getTransactionRef(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private PaymentJpaEntity toEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.id());
        entity.setOrderId(payment.orderId());
        entity.setProvider(payment.provider());
        entity.setStatus(payment.status());
        entity.setAmount(payment.amount());
        entity.setTransactionRef(payment.transactionRef());
        entity.setCreatedAt(payment.createdAt());
        entity.setUpdatedAt(payment.updatedAt());
        return entity;
    }
}
