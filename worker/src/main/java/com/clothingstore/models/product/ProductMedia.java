package com.clothingstore.models.product;

public record ProductMedia(
        Long id,
        String objectKey,
        String url,
        String altText,
        int sortOrder
) {
}


