package com.clothingstore.repositories.cache;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
public class RedisCatalogCache implements CatalogCache {

    private static final String PRODUCT_LIST_KEY = "catalog:products";
    private static final String PRODUCT_DETAIL_PREFIX = "catalog:product:";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCatalogCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<List<Product>> getProductList() {
        try {
            return Optional.ofNullable((List<Product>) redisTemplate.opsForValue().get(PRODUCT_LIST_KEY));
        } catch (SerializationException | RedisSystemException exception) {
            redisTemplate.delete(PRODUCT_LIST_KEY);
            return Optional.empty();
        }
    }

    @Override
    public void putProductList(List<Product> products) {
        redisTemplate.opsForValue().set(PRODUCT_LIST_KEY, products, TTL);
    }

    @Override
    public Optional<Product> getProductDetail(String slug) {
        String key = PRODUCT_DETAIL_PREFIX + slug;
        try {
            return Optional.ofNullable((Product) redisTemplate.opsForValue().get(key));
        } catch (SerializationException | RedisSystemException exception) {
            redisTemplate.delete(key);
            return Optional.empty();
        }
    }

    @Override
    public void putProductDetail(Product product) {
        redisTemplate.opsForValue().set(PRODUCT_DETAIL_PREFIX + product.slug(), product, TTL);
    }

    @Override
    public void evictAll() {
        redisTemplate.delete(PRODUCT_LIST_KEY);
        Set<String> detailKeys = redisTemplate.keys(PRODUCT_DETAIL_PREFIX + "*");
        if (detailKeys != null && !detailKeys.isEmpty()) {
            redisTemplate.delete(detailKeys);
        }
    }
}
