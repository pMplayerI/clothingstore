package com.clothingstore.services.product.admin;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetAdminProductUseCase {

    private final ProductRepository productRepository;

    public GetAdminProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Optional<Product> execute(Long id) {
        return productRepository.findById(id);
    }
}
