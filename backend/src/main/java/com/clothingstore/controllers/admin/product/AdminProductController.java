package com.clothingstore.controllers.admin.product;


import com.clothingstore.dtos.admin.product.AdminProductRequest;
import com.clothingstore.dtos.product.ProductResponse;
import com.clothingstore.services.product.admin.CreateProductUseCase;
import com.clothingstore.services.product.admin.DeleteProductUseCase;
import com.clothingstore.services.product.admin.GetAdminProductUseCase;
import com.clothingstore.services.product.admin.HardDeleteProductUseCase;
import com.clothingstore.services.product.admin.ListAdminProductsUseCase;
import com.clothingstore.services.product.admin.UpdateProductUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ListAdminProductsUseCase listAdminProducts;
    private final GetAdminProductUseCase getAdminProduct;
    private final CreateProductUseCase createProduct;
    private final UpdateProductUseCase updateProduct;
    private final DeleteProductUseCase deleteProduct;
    private final HardDeleteProductUseCase hardDeleteProduct;

    public AdminProductController(
            ListAdminProductsUseCase listAdminProducts,
            GetAdminProductUseCase getAdminProduct,
            CreateProductUseCase createProduct,
            UpdateProductUseCase updateProduct,
            DeleteProductUseCase deleteProduct,
            HardDeleteProductUseCase hardDeleteProduct
    ) {
        this.listAdminProducts = listAdminProducts;
        this.getAdminProduct = getAdminProduct;
        this.createProduct = createProduct;
        this.updateProduct = updateProduct;
        this.deleteProduct = deleteProduct;
        this.hardDeleteProduct = hardDeleteProduct;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return listAdminProducts.execute().stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> detail(@PathVariable Long id) {
        return getAdminProduct.execute(id)
                .map(ProductResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody AdminProductRequest request) {
        try {
            return ResponseEntity.ok(ProductResponse.from(createProduct.execute(request.toProduct(null))));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody AdminProductRequest request) {
        try {
            return ResponseEntity.ok(ProductResponse.from(updateProduct.execute(request.toProduct(id))));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteProduct.execute(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDelete(@PathVariable Long id) {
        hardDeleteProduct.execute(id);
        return ResponseEntity.noContent().build();
    }
}
