package com.clothingstore.services.product.admin;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class DeleteProductUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;

    public DeleteProductUseCase(ProductRepository productRepository, CatalogCache catalogCache) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
    }

    public void execute(Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        productRepository.save(new Product(
                product.id(),
                product.name(),
                product.slug(),
                product.description(),
                product.category(),
                product.price(),
                "INACTIVE",
                product.variants(),
                product.media()
        ));
        catalogCache.evictAll();
    }
}
