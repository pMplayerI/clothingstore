package com.clothingstore.adapters.persistence.loyalty;

import com.clothingstore.ports.persistence.LoyaltyRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class LoyaltyPersistenceAdapter implements LoyaltyRepository {

    private static final String PURCHASE_TYPE = "PURCHASE";

    private final LoyaltyAccountJpaRepository accountRepository;
    private final LoyaltyTransactionJpaRepository transactionRepository;

    public LoyaltyPersistenceAdapter(
            LoyaltyAccountJpaRepository accountRepository,
            LoyaltyTransactionJpaRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public int getPoints(Long userId) {
        return accountRepository.findById(userId).map(LoyaltyAccountJpaEntity::getPoints).orElse(0);
    }

    @Override
    public void addPoints(Long userId, Long orderId, int points) {
        if (points <= 0 || transactionRepository.existsByUserIdAndOrderIdAndType(userId, orderId, PURCHASE_TYPE)) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LoyaltyAccountJpaEntity account = accountRepository.findById(userId).orElseGet(() -> {
            LoyaltyAccountJpaEntity entity = new LoyaltyAccountJpaEntity();
            entity.setUserId(userId);
            entity.setPoints(0);
            return entity;
        });
        account.setPoints(account.getPoints() + points);
        account.setUpdatedAt(now);
        accountRepository.save(account);

        LoyaltyTransactionJpaEntity transaction = new LoyaltyTransactionJpaEntity();
        transaction.setUserId(userId);
        transaction.setOrderId(orderId);
        transaction.setPoints(points);
        transaction.setType(PURCHASE_TYPE);
        transaction.setCreatedAt(now);
        transactionRepository.save(transaction);
    }
}
