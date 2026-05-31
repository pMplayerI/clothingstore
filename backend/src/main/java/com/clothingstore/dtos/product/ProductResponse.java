package com.clothingstore.dtos.product;

import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        String description,
        String category,
        BigDecimal price,
        String status,
        List<ProductVariantResponse> variants,
        List<ProductMediaResponse> media
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id(),
                product.name(),
                product.slug(),
                product.description(),
                product.category().name(),
                product.price(),
                product.status(),
                product.variants().stream().map(ProductVariantResponse::from).toList(),
                product.media().stream().map(ProductMediaResponse::from).toList()
        );
    }

    public record ProductVariantResponse(
            Long id,
            String size,
            String color,
            String sku,
            BigDecimal price,
            int stockQuantity,
            String status
    ) {
        public static ProductVariantResponse from(ProductVariant variant) {
            return new ProductVariantResponse(
                    variant.id(),
                    variant.size(),
                    variant.color(),
                    variant.sku(),
                    variant.price(),
                    variant.stockQuantity(),
                    variant.status()
            );
        }
    }

    public record ProductMediaResponse(
            Long id,
            String objectKey,
            String url,
            String altText,
            int sortOrder
    ) {
        public static ProductMediaResponse from(ProductMedia media) {
            return new ProductMediaResponse(
                    media.id(),
                    media.objectKey(),
                    media.url(),
                    media.altText(),
                    media.sortOrder()
            );
        }
    }
}
