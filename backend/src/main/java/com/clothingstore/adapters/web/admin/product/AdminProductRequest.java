package com.clothingstore.adapters.web.admin.product;

import com.clothingstore.domain.product.Product;
import com.clothingstore.domain.product.ProductCategory;
import com.clothingstore.domain.product.ProductMedia;
import com.clothingstore.domain.product.ProductVariant;

import java.math.BigDecimal;
import java.util.List;

public record AdminProductRequest(
        String name,
        String slug,
        String description,
        String category,
        BigDecimal price,
        String status,
        List<AdminProductVariantRequest> variants,
        List<AdminProductMediaRequest> media
) {
    public Product toProduct(Long id) {
        return new Product(
                id,
                name,
                slug,
                description,
                ProductCategory.valueOf(category),
                price,
                status,
                variants.stream().map(AdminProductVariantRequest::toVariant).toList(),
                media.stream().map(AdminProductMediaRequest::toMedia).toList()
        );
    }

    public record AdminProductVariantRequest(
            Long id,
            String size,
            String color,
            String sku,
            BigDecimal price,
            int stockQuantity
    ) {
        ProductVariant toVariant() {
            return new ProductVariant(id == null || id == 0 ? null : id, size, color, sku, price, stockQuantity);
        }
    }

    public record AdminProductMediaRequest(
            Long id,
            String objectKey,
            String url,
            String altText,
            int sortOrder
    ) {
        ProductMedia toMedia() {
            return new ProductMedia(id == null || id == 0 ? null : id, objectKey, url, altText, sortOrder);
        }
    }
}
