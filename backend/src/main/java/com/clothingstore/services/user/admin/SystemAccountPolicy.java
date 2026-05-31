package com.clothingstore.services.user.admin;

import com.clothingstore.models.user.User;

import java.util.Set;

final class SystemAccountPolicy {

    static final String ADMIN_EMAIL = "admin@clothingstore.local";
    static final String TOMBSTONE_EMAIL = "deleted-user@clothingstore.local";

    private static final Set<String> SYSTEM_ACCOUNT_EMAILS = Set.of(ADMIN_EMAIL, TOMBSTONE_EMAIL);

    private SystemAccountPolicy() {
    }

    static boolean isSystemAccount(User user) {
        return user != null && SYSTEM_ACCOUNT_EMAILS.contains(user.email());
    }

    static void rejectSystemAccountMutation(User user) {
        if (isSystemAccount(user)) {
            throw new IllegalArgumentException("Không thể thay đổi tài khoản hệ thống");
        }
    }
}
