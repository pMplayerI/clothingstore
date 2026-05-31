package com.clothingstore.adapters.persistence.inventory;

import com.clothingstore.domain.inventory.InventoryTransactionStatus;
import com.clothingstore.domain.inventory.InventoryTransactionType;
import com.clothingstore.ports.persistence.InventoryRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class InventoryPersistenceAdapter implements InventoryRepository {

    private final InventoryTransactionJpaRepository transactionRepository;
    private final ProductVariantStockJpaRepository stockRepository;

    public InventoryPersistenceAdapter(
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
