package com.clothingstore.repositories.persistence.product;

import com.clothingstore.models.product.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAllActive();

    Optional<Product> findBySlug(String slug);

    Optional<Product> findById(Long id);

    List<Product> findAllForAdmin();

    boolean hasProducts();

    Product save(Product product);

    void delete(Long id);
}


