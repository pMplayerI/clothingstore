package com.clothingstore.services.product;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetProductDetailUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;

    public GetProductDetailUseCase(ProductRepository productRepository, CatalogCache catalogCache) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
    }

    public Optional<Product> execute(String slug) {
        return catalogCache.getProductDetail(slug).or(() -> {
            Optional<Product> product = productRepository.findBySlug(slug);
            product.ifPresent(catalogCache::putProductDetail);
            return product;
        });
    }
}
