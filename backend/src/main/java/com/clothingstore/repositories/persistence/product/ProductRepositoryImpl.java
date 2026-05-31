package com.clothingstore.repositories.persistence.product;


import com.clothingstore.models.product.ProductJpaEntity;
import com.clothingstore.models.product.ProductMediaJpaEntity;
import com.clothingstore.models.product.ProductVariantJpaEntity;
import com.clothingstore.models.product.Product;
import com.clothingstore.models.product.ProductMedia;
import com.clothingstore.models.product.ProductVariant;
import com.clothingstore.repositories.persistence.product.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final ProductJpaRepository productJpaRepository;

    public ProductRepositoryImpl(ProductJpaRepository productJpaRepository) {
        this.productJpaRepository = productJpaRepository;
    }

    @Override
    public List<Product> findAllActive() {
        return productJpaRepository.findByStatusOrderByIdAsc(ACTIVE_STATUS).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        return productJpaRepository.findBySlugAndStatus(slug, ACTIVE_STATUS).map(this::toDomain);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productJpaRepository.findWithVariantsAndMediaById(id).map(this::toDomain);
    }

    @Override
    public List<Product> findAllForAdmin() {
        return productJpaRepository.findAllByOrderByIdAsc().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean hasProducts() {
        return productJpaRepository.count() > 0;
    }

    @Override
    public Product save(Product product) {
        return toDomain(productJpaRepository.save(toEntity(product)));
    }

    @Override
    public void delete(Long id) {
        productJpaRepository.deleteById(id);
    }

    private Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getPrice(),
                entity.getStatus(),
                entity.getVariants().stream()
                        .map(variant -> new ProductVariant(
                                variant.getId(),
                                variant.getSize(),
                                variant.getColor(),
                                variant.getSku(),
                                variant.getPrice(),
                                variant.getStockQuantity(),
                                variant.getStatus()))
                        .toList(),
                entity.getMedia().stream()
                        .map(media -> new ProductMedia(
                                media.getId(),
                                media.getObjectKey(),
                                media.getUrl(),
                                media.getAltText(),
                                media.getSortOrder()))
                        .toList()
        );
    }

    private ProductJpaEntity toEntity(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.setId(product.id());
        entity.setName(product.name());
        entity.setSlug(product.slug());
        entity.setDescription(product.description());
        entity.setCategory(product.category());
        entity.setPrice(product.price());
        entity.setStatus(product.status());

        product.variants().forEach(variant -> {
            ProductVariantJpaEntity variantEntity = new ProductVariantJpaEntity();
            variantEntity.setId(variant.id());
            variantEntity.setSize(variant.size());
            variantEntity.setColor(variant.color());
            variantEntity.setSku(variant.sku());
            variantEntity.setPrice(variant.price());
            variantEntity.setStockQuantity(variant.stockQuantity());
            variantEntity.setStatus(variant.status());
            entity.addVariant(variantEntity);
        });

        product.media().forEach(media -> {
            ProductMediaJpaEntity mediaEntity = new ProductMediaJpaEntity();
            mediaEntity.setId(media.id());
            mediaEntity.setObjectKey(media.objectKey());
            mediaEntity.setUrl(media.url());
            mediaEntity.setAltText(media.altText());
            mediaEntity.setSortOrder(media.sortOrder());
            entity.addMedia(mediaEntity);
        });

        return entity;
    }
}
