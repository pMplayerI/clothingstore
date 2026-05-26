package com.clothingstore.adapters.web.auth;

public record LoginRequest(
        String email,
        String password
) {
}
