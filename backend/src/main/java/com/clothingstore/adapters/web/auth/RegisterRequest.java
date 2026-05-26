package com.clothingstore.adapters.web.auth;

public record RegisterRequest(
        String email,
        String password,
        String fullName
) {
}
