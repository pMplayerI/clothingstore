package com.clothingstore.repositories.cache;

import com.clothingstore.models.product.Product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CatalogCache {
    Optional<List<Product>> getProductList();

    void putProductList(List<Product> products);

    Optional<Product> getProductDetail(String slug);

    void putProductDetail(Product product);

    void evictAll();

    void evictAfterStockChange(Collection<String> productSlugs);
}


