package com.clothingstore.repositories.cache;

import com.clothingstore.models.cart.Cart;
import com.clothingstore.repositories.cache.CartCache;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@Component
public class RedisCartCache implements CartCache {

    private static final String CART_PREFIX = "cart:user:";
    private static final Duration TTL = Duration.ofDays(7);

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCartCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<Cart> get(Long userId) {
        String key = key(userId);
        try {
            return Optional.ofNullable((Cart) redisTemplate.opsForValue().get(key));
        } catch (SerializationException | RedisSystemException exception) {
            redisTemplate.delete(key);
            return Optional.empty();
        }
    }

    @Override
    public void put(Cart cart) {
        redisTemplate.opsForValue().set(key(cart.userId()), cart, TTL);
    }

    @Override
    public boolean delete(Long userId) {
        return Boolean.TRUE.equals(redisTemplate.delete(key(userId)));
    }

    @Override
    public void deleteContainingProduct(String productSlug, Set<Long> variantIds) {
        Set<String> keys = redisTemplate.keys(CART_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return;
        }

        keys.forEach(key -> {
            try {
                Cart cart = (Cart) redisTemplate.opsForValue().get(key);
                if (cart == null) {
                    return;
                }
                boolean containsProduct = cart.items().stream().anyMatch(item ->
                        item.productSlug().equals(productSlug) || variantIds.contains(item.variantId())
                );
                if (containsProduct) {
                    redisTemplate.delete(key);
                }
            } catch (SerializationException | RedisSystemException exception) {
                redisTemplate.delete(key);
            }
        });
    }

    private String key(Long userId) {
        return CART_PREFIX + userId;
    }
}
