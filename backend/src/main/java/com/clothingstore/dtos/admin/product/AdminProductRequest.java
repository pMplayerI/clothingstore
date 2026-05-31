package com.clothingstore.dtos.admin.product;

import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductCategory;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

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
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

    public Product toProduct(Long id) {
        validateSlug();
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

    private void validateSlug() {
        if (slug == null || !SLUG_PATTERN.matcher(slug).matches()) {
            throw new IllegalArgumentException("Slug chỉ được gồm chữ thường, số và dấu gạch ngang, ví dụ: ao-khoac-den.");
        }
    }

    public record AdminProductVariantRequest(
            Long id,
            String size,
            String color,
            String sku,
            BigDecimal price,
            int stockQuantity,
            String status
    ) {
        ProductVariant toVariant() {
            return new ProductVariant(id == null || id == 0 ? null : id, size, color, sku, price, stockQuantity, status);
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
