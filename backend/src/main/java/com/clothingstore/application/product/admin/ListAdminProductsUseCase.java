package com.clothingstore.application.product.admin;

import com.clothingstore.domain.product.Product;
import com.clothingstore.ports.persistence.ProductRepository;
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
