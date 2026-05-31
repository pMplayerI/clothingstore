package com.clothingstore.dtos.auth;

public record RegisterRequest(
        String email,
        String password,
        String fullName
) {
}
