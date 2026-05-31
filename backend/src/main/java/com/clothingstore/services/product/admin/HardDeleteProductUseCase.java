package com.clothingstore.services.product.admin;

import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.cache.CatalogCache;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import com.clothingstore.repositories.storage.ObjectStorage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HardDeleteProductUseCase {

    private final ProductRepository productRepository;
    private final CatalogCache catalogCache;
    private final CartCache cartCache;
    private final ObjectStorage objectStorage;
    private final JdbcTemplate jdbcTemplate;

    public HardDeleteProductUseCase(
            ProductRepository productRepository,
            CatalogCache catalogCache,
            CartCache cartCache,
            ObjectStorage objectStorage,
            JdbcTemplate jdbcTemplate
    ) {
        this.productRepository = productRepository;
        this.catalogCache = catalogCache;
        this.cartCache = cartCache;
        this.objectStorage = objectStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void execute(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        Set<Long> variantIds = product.variants().stream()
                .map(ProductVariant::id)
                .filter(variantId -> variantId != null)
                .collect(Collectors.toSet());
        List<String> objectKeys = product.media().stream()
                .map(ProductMedia::objectKey)
                .filter(objectKey -> objectKey != null && !objectKey.isBlank())
                .toList();

        anonymizeOrderItems(product, variantIds);
        deleteInventoryTransactions(variantIds);
        productRepository.delete(id);
        objectKeys.forEach(objectStorage::delete);
        cartCache.deleteContainingProduct(product.slug(), variantIds);
        catalogCache.evictAll();
    }

    private void anonymizeOrderItems(Product product, Set<Long> variantIds) {
        if (variantIds.isEmpty()) {
            jdbcTemplate.update(
                    "UPDATE order_items SET product_slug = ?, product_name = ? WHERE product_slug = ?",
                    "deleted-product-" + product.id(),
                    "Deleted product",
                    product.slug()
            );
            return;
        }

        String placeholders = variantIds.stream().map(ignored -> "?").collect(Collectors.joining(","));
        Object[] parameters = new Object[variantIds.size() + 3];
        parameters[0] = "deleted-product-" + product.id();
        parameters[1] = "Deleted product";
        int index = 2;
        for (Long variantId : variantIds) {
            parameters[index++] = variantId;
        }
        parameters[index] = product.slug();

        jdbcTemplate.update(
                "UPDATE order_items SET product_slug = ?, product_name = ? WHERE variant_id IN (" + placeholders + ") OR product_slug = ?",
                parameters
        );
    }

    private void deleteInventoryTransactions(Set<Long> variantIds) {
        if (variantIds.isEmpty()) {
            return;
        }

        String placeholders = variantIds.stream().map(ignored -> "?").collect(Collectors.joining(","));
        jdbcTemplate.update("DELETE FROM inventory_transactions WHERE variant_id IN (" + placeholders + ")", variantIds.toArray());
    }
}
