package com.clothingstore.services.product.admin;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdateProductUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;

    public UpdateProductUseCase(ProductRepository productRepository, CatalogCache catalogCache) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
    }

    public Product execute(Product product) {
        productRepository.findById(product.id()).orElseThrow();
        Product saved = productRepository.save(product);
        catalogCache.evictAll();
        return saved;
    }
}
