package com.clothingstore.services.product;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListProductsUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;

    public ListProductsUseCase(ProductRepository productRepository, CatalogCache catalogCache) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
    }

    public List<Product> execute() {
        return catalogCache.getProductList().orElseGet(() -> {
            List<Product> products = productRepository.findAllActive();
            catalogCache.putProductList(products);
            return products;
        });
    }
}
