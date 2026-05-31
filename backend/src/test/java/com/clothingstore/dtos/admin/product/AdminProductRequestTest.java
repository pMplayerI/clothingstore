package com.clothingstore.dtos.admin.product;

import com.clothingstore.models.product.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdminProductRequestTest {

    @Test
    void acceptsSafeUrlSegmentSlug() {
        AdminProductRequest request = validRequest("ao-khoac-den");

        Product product = request.toProduct(null);

        assertThat(product.slug()).isEqualTo("ao-khoac-den");
    }

    @Test
    void rejectsSlugWithSlashBecauseItWouldBreakProductRoutes() {
        AdminProductRequest request = validRequest("ao/khoac");

        assertThatThrownBy(() -> request.toProduct(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slug chỉ được gồm chữ thường, số và dấu gạch ngang, ví dụ: ao-khoac-den.");
    }

    @Test
    void rejectsSlugWithWhitespaceBecauseCatalogLinksUseSlugAsSinglePathSegment() {
        AdminProductRequest request = validRequest("ao khoac");

        assertThatThrownBy(() -> request.toProduct(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slug chỉ được gồm chữ thường, số và dấu gạch ngang, ví dụ: ao-khoac-den.");
    }

    @Test
    void rejectsSlugWithQuerySyntaxBecauseItIsNotAPlainPathSegment() {
        AdminProductRequest request = validRequest("ao-khoac?size=m");

        assertThatThrownBy(() -> request.toProduct(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slug chỉ được gồm chữ thường, số và dấu gạch ngang, ví dụ: ao-khoac-den.");
    }

    private AdminProductRequest validRequest(String slug) {
        return new AdminProductRequest(
                "Áo khoác đen",
                slug,
                "Mô tả",
                "JACKET",
                new BigDecimal("100000"),
                "ACTIVE",
                List.of(new AdminProductRequest.AdminProductVariantRequest(
                        null,
                        "M",
                        "Đen",
                        "SKU-1",
                        new BigDecimal("100000"),
                        10,
                        "ACTIVE"
                )),
                List.of(new AdminProductRequest.AdminProductMediaRequest(
                        null,
                        "products/a.jpg",
                        "http://cdn/a.jpg",
                        "Áo khoác đen",
                        1
                ))
        );
    }
}
