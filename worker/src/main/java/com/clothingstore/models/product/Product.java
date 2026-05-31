package com.clothingstore.models.product;

import java.math.BigDecimal;
import java.util.List;

public record Product(
        Long id,
        String name,
        String slug,
        String description,
        ProductCategory category,
        BigDecimal price,
        String status,
        List<ProductVariant> variants,
        List<ProductMedia> media
) {
}


