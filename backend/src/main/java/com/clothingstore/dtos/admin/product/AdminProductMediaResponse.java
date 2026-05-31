package com.clothingstore.dtos.admin.product;

public record AdminProductMediaResponse(
        Long id,
        String objectKey,
        String url,
        String altText,
        int sortOrder
) {
}
