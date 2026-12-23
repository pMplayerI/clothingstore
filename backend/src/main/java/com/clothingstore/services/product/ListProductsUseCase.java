package com.clothingstore.services.product;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ListProductsUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;
    private final AtomicReference<CompletableFuture<List<Product>>> rebuilding = new AtomicReference<>();

    public ListProductsUseCase(ProductRepository productRepository, CatalogCache catalogCache) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
    }

    public List<Product> execute() {
        return catalogCache.getProductList().orElseGet(this::rebuild);
    }

    /** When the list expires, one request reads the database and everyone else who missed shares its result. */
    private List<Product> rebuild() {
        CompletableFuture<List<Product>> mine = new CompletableFuture<>();
        CompletableFuture<List<Product>> running = rebuilding.compareAndExchange(null, mine);
        if (running != null) {
            return running.join();
        }
        try {
            List<Product> products = productRepository.findAllActive();
            catalogCache.putProductList(products);
            mine.complete(products);
            return products;
        } catch (RuntimeException exception) {
            mine.completeExceptionally(exception);
            throw exception;
        } finally {
            rebuilding.set(null);
        }
    }
}
