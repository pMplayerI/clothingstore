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
        InventoryTransactionJpaEntity transaction = new InventoryTransactionJpaEntity();
        transaction.setOrderId(orderId);
        transaction.setVariantId(variantId);
        transaction.setType(InventoryTransactionType.DEDUCT);
        transaction.setQuantity(quantity);
        transaction.setStatus(updatedRows == 1 ? InventoryTransactionStatus.SUCCESS : InventoryTransactionStatus.FAILED);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
        return updatedRows == 1;
    }
}


