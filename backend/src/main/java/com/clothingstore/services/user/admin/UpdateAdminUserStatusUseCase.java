package com.clothingstore.services.user.admin;

import com.clothingstore.models.user.User;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class UpdateAdminUserStatusUseCase {

    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "INACTIVE");

    private final UserRepository userRepository;

    public UpdateAdminUserStatusUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User execute(Long currentUserId, Long targetUserId, String status) {
        if (currentUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Không thể tự thay đổi trạng thái của chính mình");
        }

        String normalizedStatus = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid user status");
        }

        User user = userRepository.findById(targetUserId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        SystemAccountPolicy.rejectSystemAccountMutation(user);
        return userRepository.save(new User(
                user.id(),
                user.email(),
                user.passwordHash(),
                user.fullName(),
                user.role(),
                normalizedStatus
        ));
    }
}
