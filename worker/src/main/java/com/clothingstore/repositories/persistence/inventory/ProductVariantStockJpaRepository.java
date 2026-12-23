package com.clothingstore.repositories.persistence.inventory;

import com.clothingstore.repositories.persistence.product.ProductVariantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductVariantStockJpaRepository extends JpaRepository<ProductVariantJpaEntity, Long> {

    boolean existsByIdAndStockQuantityGreaterThanEqual(Long id, int stockQuantity);

    @Modifying
    @Query("""
            update ProductVariantJpaEntity variant
            set variant.stockQuantity = variant.stockQuantity - :quantity
            where variant.id = :variantId and variant.stockQuantity >= :quantity
            """)
    int deductStock(@Param("variantId") Long variantId, @Param("quantity") int quantity);

    @Modifying
    @Query("""
            update ProductVariantJpaEntity variant
            set variant.stockQuantity = variant.stockQuantity + :quantity
            where variant.id = :variantId
            """)
    int restoreStock(@Param("variantId") Long variantId, @Param("quantity") int quantity);
}


