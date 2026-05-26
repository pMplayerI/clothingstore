package com.clothingstore.adapters.web.admin.product;

import com.clothingstore.adapters.web.product.ProductResponse;
import com.clothingstore.application.product.admin.CreateProductUseCase;
import com.clothingstore.application.product.admin.DeleteProductUseCase;
import com.clothingstore.application.product.admin.GetAdminProductUseCase;
import com.clothingstore.application.product.admin.ListAdminProductsUseCase;
import com.clothingstore.application.product.admin.UpdateProductUseCase;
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

    public AdminProductController(
            ListAdminProductsUseCase listAdminProducts,
            GetAdminProductUseCase getAdminProduct,
            CreateProductUseCase createProduct,
            UpdateProductUseCase updateProduct,
            DeleteProductUseCase deleteProduct
    ) {
        this.listAdminProducts = listAdminProducts;
        this.getAdminProduct = getAdminProduct;
        this.createProduct = createProduct;
        this.updateProduct = updateProduct;
        this.deleteProduct = deleteProduct;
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
    public ProductResponse create(@RequestBody AdminProductRequest request) {
        return ProductResponse.from(createProduct.execute(request.toProduct(null)));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @RequestBody AdminProductRequest request) {
        return ProductResponse.from(updateProduct.execute(request.toProduct(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteProduct.execute(id);
        return ResponseEntity.noContent().build();
    }
}
