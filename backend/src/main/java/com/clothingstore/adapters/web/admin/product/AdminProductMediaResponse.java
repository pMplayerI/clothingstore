package com.clothingstore.adapters.web.admin.product;

public record AdminProductMediaResponse(
        Long id,
        String objectKey,
        String url,
        String altText,
        int sortOrder
) {
}
