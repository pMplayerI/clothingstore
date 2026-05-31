package com.clothingstore.domain.product;

public record ProductMedia(
        Long id,
        String objectKey,
        String url,
        String altText,
        int sortOrder
) {
}
