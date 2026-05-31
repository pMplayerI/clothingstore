package com.clothingstore.services.product.admin;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAdminProductsUseCase {

    private final ProductRepository productRepository;

    public ListAdminProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> execute() {
        return productRepository.findAllForAdmin();
    }
}
