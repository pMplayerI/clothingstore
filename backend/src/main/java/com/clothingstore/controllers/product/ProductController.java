package com.clothingstore.controllers.product;


import com.clothingstore.dtos.product.ProductResponse;
import com.clothingstore.services.product.GetProductDetailUseCase;
import com.clothingstore.services.product.ListProductsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ListProductsUseCase listProducts;
    private final GetProductDetailUseCase getProductDetail;

    public ProductController(ListProductsUseCase listProducts, GetProductDetailUseCase getProductDetail) {
        this.listProducts = listProducts;
        this.getProductDetail = getProductDetail;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return listProducts.execute().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ProductResponse> detail(@PathVariable String slug) {
        return getProductDetail.execute(slug)
                .map(ProductResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
