package com.clothingstore.adapters.web.admin.account;

import com.clothingstore.domain.user.User;
import com.clothingstore.domain.user.UserRole;

public record AdminAccountResponse(
        Long id,
        String email,
        String fullName,
        UserRole role,
        String status
) {
    public static AdminAccountResponse from(User user) {
        return new AdminAccountResponse(
                user.id(),
                user.email(),
                user.fullName(),
                user.role(),
                user.status()
        );
    }
}
