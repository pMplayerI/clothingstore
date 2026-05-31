package com.clothingstore.repositories.persistence.product;


import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Long> {

    @EntityGraph(attributePaths = {"variants", "media"})
    List<ProductJpaEntity> findByStatusOrderByIdAsc(String status);

    @EntityGraph(attributePaths = {"variants", "media"})
    Optional<ProductJpaEntity> findBySlugAndStatus(String slug, String status);

    @EntityGraph(attributePaths = {"variants", "media"})
    List<ProductJpaEntity> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"variants", "media"})
    Optional<ProductJpaEntity> findWithVariantsAndMediaById(Long id);
}
