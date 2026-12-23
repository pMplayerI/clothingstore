package com.clothingstore.repositories.cache;

import com.clothingstore.models.product.Product;
import com.clothingstore.repositories.cache.CatalogCache;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.ExpirationOptions;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class RedisCatalogCache implements CatalogCache {

    private static final String PRODUCT_LIST_KEY = "catalog:products";
    private static final String PRODUCT_DETAIL_PREFIX = "catalog:product:";
    private static final Duration TTL = Duration.ofMinutes(10);
    /** The list is rebuilt at most this often while orders keep coming in. Checkout always reads stock from the database. */
    private static final Duration LIST_MAX_STALENESS = Duration.ofSeconds(5);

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
        redisTemplate.delete(redisTemplate.keys(PRODUCT_DETAIL_PREFIX + "*"));
    }

    /**
     * An order only touches the stock of the products in it, so only their detail pages are dropped. The list is
     * shared by every visitor and expensive to rebuild: it keeps serving for a few more seconds. The LT option never
     * extends an expiry that is already closer, so a steady stream of orders cannot keep a stale list alive.
     */
    @Override
    public void evictAfterStockChange(Collection<String> productSlugs) {
        redisTemplate.delete(productSlugs.stream().distinct().map(slug -> PRODUCT_DETAIL_PREFIX + slug).toList());
        redisTemplate.expire(PRODUCT_LIST_KEY, Expiration.from(LIST_MAX_STALENESS), ExpirationOptions.builder().lt().build());
    }
}
