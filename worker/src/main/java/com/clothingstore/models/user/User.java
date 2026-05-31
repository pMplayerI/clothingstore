package com.clothingstore.models.user;

public record User(
        Long id,
        String email,
        String passwordHash,
        String fullName,
        UserRole role,
        String status
) {
}


