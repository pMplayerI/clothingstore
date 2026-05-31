package com.clothingstore.services.user.admin;

import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdateAdminUserRoleUseCase {

    private final UserRepository userRepository;

    public UpdateAdminUserRoleUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User execute(Long currentUserId, Long targetUserId, UserRole role) {
        if (currentUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Không thể tự thay đổi role của chính mình");
        }

        User user = userRepository.findById(targetUserId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        SystemAccountPolicy.rejectSystemAccountMutation(user);
        return userRepository.save(new User(
                user.id(),
                user.email(),
                user.passwordHash(),
                user.fullName(),
                role,
                user.status()
        ));
    }
}
