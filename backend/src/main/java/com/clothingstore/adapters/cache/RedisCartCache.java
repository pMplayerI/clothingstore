package com.clothingstore.adapters.cache;

import com.clothingstore.domain.cart.Cart;
import com.clothingstore.ports.cache.CartCache;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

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
    public void delete(Long userId) {
        redisTemplate.delete(key(userId));
    }

    private String key(Long userId) {
        return CART_PREFIX + userId;
    }
}
