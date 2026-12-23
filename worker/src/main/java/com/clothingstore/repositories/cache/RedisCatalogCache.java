package com.clothingstore.repositories.cache;

import org.springframework.data.redis.connection.ExpirationOptions;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;

@Component
public class RedisCatalogCache implements CatalogCache {

    private static final String PRODUCT_LIST_KEY = "catalog:products";
    private static final String PRODUCT_DETAIL_PREFIX = "catalog:product:";
    /** The list is rebuilt at most this often while orders keep coming in. Checkout always reads stock from the database. */
    private static final Duration LIST_MAX_STALENESS = Duration.ofSeconds(5);

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCatalogCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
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
