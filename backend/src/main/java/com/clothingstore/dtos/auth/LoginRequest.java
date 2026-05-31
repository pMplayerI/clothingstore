package com.clothingstore.dtos.auth;

public record LoginRequest(
        String email,
        String password
) {
}
