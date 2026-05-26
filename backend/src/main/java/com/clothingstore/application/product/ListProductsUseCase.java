package com.clothingstore.application.product;

import com.clothingstore.domain.product.Product;
import com.clothingstore.ports.cache.CatalogCache;
import com.clothingstore.ports.persistence.ProductRepository;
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
