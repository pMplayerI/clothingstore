package com.clothingstore.adapters.web.auth;

import com.clothingstore.domain.user.User;

public record AuthResponse(
        Long id,
        String email,
        String fullName,
        String role
) {
    public static AuthResponse from(User user) {
        return new AuthResponse(user.id(), user.email(), user.fullName(), user.role().name());
    }
}
