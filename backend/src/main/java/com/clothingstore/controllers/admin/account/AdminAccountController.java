package com.clothingstore.controllers.admin.account;


import com.clothingstore.dtos.admin.account.AdminAccountResponse;
import com.clothingstore.dtos.admin.account.UpdateAdminAccountRoleRequest;
import com.clothingstore.dtos.admin.account.UpdateAdminAccountStatusRequest;
import com.clothingstore.middlewares.security.CurrentUserResolver;
import com.clothingstore.services.user.admin.HardDeleteAdminUserUseCase;
import com.clothingstore.services.user.admin.ListAdminUsersUseCase;
import com.clothingstore.services.user.admin.UpdateAdminUserRoleUseCase;
import com.clothingstore.services.user.admin.UpdateAdminUserStatusUseCase;
import com.clothingstore.models.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/accounts")
public class AdminAccountController {

    private final ListAdminUsersUseCase listAdminUsers;
    private final UpdateAdminUserRoleUseCase updateAdminUserRole;
    private final UpdateAdminUserStatusUseCase updateAdminUserStatus;
    private final HardDeleteAdminUserUseCase hardDeleteAdminUser;
    private final CurrentUserResolver currentUserResolver;

    public AdminAccountController(
            ListAdminUsersUseCase listAdminUsers,
            UpdateAdminUserRoleUseCase updateAdminUserRole,
            UpdateAdminUserStatusUseCase updateAdminUserStatus,
            HardDeleteAdminUserUseCase hardDeleteAdminUser,
            CurrentUserResolver currentUserResolver
    ) {
        this.listAdminUsers = listAdminUsers;
        this.updateAdminUserRole = updateAdminUserRole;
        this.updateAdminUserStatus = updateAdminUserStatus;
        this.hardDeleteAdminUser = hardDeleteAdminUser;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public List<AdminAccountResponse> list() {
        return listAdminUsers.execute().stream().map(AdminAccountResponse::from).toList();
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestBody UpdateAdminAccountRoleRequest request, Authentication authentication) {
        try {
            User currentUser = currentUserResolver.resolve(authentication);
            User updatedUser = updateAdminUserRole.execute(currentUser.id(), id, request.role());
            return ResponseEntity.ok(AdminAccountResponse.from(updatedUser));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody UpdateAdminAccountStatusRequest request, Authentication authentication) {
        try {
            User currentUser = currentUserResolver.resolve(authentication);
            User updatedUser = updateAdminUserStatus.execute(currentUser.id(), id, request.status());
            return ResponseEntity.ok(AdminAccountResponse.from(updatedUser));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<?> hardDelete(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = currentUserResolver.resolve(authentication);
            hardDeleteAdminUser.execute(currentUser.id(), id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }
}
