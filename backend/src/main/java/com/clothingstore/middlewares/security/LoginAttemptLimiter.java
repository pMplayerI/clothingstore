package com.clothingstore.middlewares.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Slows down password guessing: too many failures from one address, on one account or in total, are refused for a while. */
@Component
public class LoginAttemptLimiter {

    static final int MAX_PER_ACCOUNT = 10;
    static final int MAX_PER_ADDRESS = 100;
    public static final Duration WINDOW = Duration.ofMinutes(15);

    private final StringRedisTemplate redis;

    public LoginAttemptLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean isBlocked(String email, String address) {
        return count(accountKey(email, address)) >= MAX_PER_ACCOUNT || count(addressKey(address)) >= MAX_PER_ADDRESS;
    }

    public void recordFailure(String email, String address) {
        increment(accountKey(email, address));
        increment(addressKey(address));
    }

    public void recordSuccess(String email, String address) {
        redis.delete(accountKey(email, address));
    }

    private int count(String key) {
        String value = redis.opsForValue().get(key);
        return value == null ? 0 : Integer.parseInt(value);
    }

    private void increment(String key) {
        Long failures = redis.opsForValue().increment(key);
        if (failures != null && failures == 1) {
            redis.expire(key, WINDOW);
        }
    }

    private String accountKey(String email, String address) {
        return "login:fail:account:" + address + ":" + email;
    }

    private String addressKey(String address) {
        return "login:fail:address:" + address;
    }
}
