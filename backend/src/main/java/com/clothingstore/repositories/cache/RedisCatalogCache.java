package com.clothingstore.repositories.cache;

import com.clothingstore.models.product.Product;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Stores plain JSON and reads it back into a known type. The shared RedisTemplate writes a bare list without its element
 * type and then cannot read it, so the product list used to be deleted and queried again on every request.
 */
@Component
public class RedisCatalogCache implements CatalogCache {

    private static final String PRODUCT_LIST_KEY = "catalog:products";
    private static final String PRODUCT_DETAIL_PREFIX = "catalog:product:";
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final TypeReference<List<Product>> PRODUCT_LIST = new TypeReference<>() {
    };
    private static final TypeReference<Product> PRODUCT = new TypeReference<>() {
    };

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisCatalogCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<List<Product>> getProductList() {
        return read(PRODUCT_LIST_KEY, PRODUCT_LIST);
    }

    @Override
    public void putProductList(List<Product> products) {
        write(PRODUCT_LIST_KEY, products);
    }

    @Override
    public Optional<Product> getProductDetail(String slug) {
        return read(PRODUCT_DETAIL_PREFIX + slug, PRODUCT);
    }

    @Override
    public void putProductDetail(Product product) {
        write(PRODUCT_DETAIL_PREFIX + product.slug(), product);
    }

    @Override
    public void evictAll() {
        redisTemplate.delete(PRODUCT_LIST_KEY);
        Set<String> detailKeys = redisTemplate.keys(PRODUCT_DETAIL_PREFIX + "*");
        if (detailKeys != null && !detailKeys.isEmpty()) {
            redisTemplate.delete(detailKeys);
        }
    }

    private <T> Optional<T> read(String key, TypeReference<T> type) {
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, type));
        } catch (JsonProcessingException exception) {
            redisTemplate.delete(key);
            return Optional.empty();
        }
    }

    private void write(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), TTL);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot write " + key + " to the cache", exception);
        }
    }
}
