package com.clothingstore.repositories.persistence.inventory;

import com.clothingstore.models.inventory.InventoryTransactionStatus;
import com.clothingstore.models.inventory.InventoryTransactionType;
import com.clothingstore.repositories.persistence.inventory.InventoryRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class InventoryRepositoryImpl implements InventoryRepository {

    private final InventoryTransactionJpaRepository transactionRepository;
    private final ProductVariantStockJpaRepository stockRepository;

    public InventoryRepositoryImpl(
            InventoryTransactionJpaRepository transactionRepository,
            ProductVariantStockJpaRepository stockRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    public boolean hasStock(Long variantId, int quantity) {
        return stockRepository.existsByIdAndStockQuantityGreaterThanEqual(variantId, quantity);
    }

    @Override
    public boolean deductStock(Long orderId, Long variantId, int quantity) {
        if (transactionRepository.existsByOrderIdAndVariantIdAndType(orderId, variantId, InventoryTransactionType.DEDUCT)) {
            return true;
        }

        int updatedRows = stockRepository.deductStock(variantId, quantity);
        record(orderId, variantId, InventoryTransactionType.DEDUCT, quantity, updatedRows == 1);
        return updatedRows == 1;
    }

    @Override
    public void restoreStock(Long orderId, Long variantId, int quantity) {
        if (transactionRepository.existsByOrderIdAndVariantIdAndType(orderId, variantId, InventoryTransactionType.RESTORE)) {
            return;
        }
        record(orderId, variantId, InventoryTransactionType.RESTORE, quantity, stockRepository.restoreStock(variantId, quantity) == 1);
    }

    private void record(Long orderId, Long variantId, InventoryTransactionType type, int quantity, boolean succeeded) {
        InventoryTransactionJpaEntity transaction = new InventoryTransactionJpaEntity();
        transaction.setOrderId(orderId);
        transaction.setVariantId(variantId);
        transaction.setType(type);
        transaction.setQuantity(quantity);
        transaction.setStatus(succeeded ? InventoryTransactionStatus.SUCCESS : InventoryTransactionStatus.FAILED);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }
}


