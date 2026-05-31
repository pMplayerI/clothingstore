package com.clothingstore.dtos.admin.account;

import com.clothingstore.models.user.UserRole;

public record UpdateAdminAccountRoleRequest(UserRole role) {
}
