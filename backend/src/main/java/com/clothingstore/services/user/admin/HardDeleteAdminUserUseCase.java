package com.clothingstore.services.user.admin;

import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.cache.CartCache;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HardDeleteAdminUserUseCase {

    private static final String TOMBSTONE_NAME = "Deleted user";
    private static final String TOMBSTONE_PASSWORD_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhiT5L4NsDcYBJVscA3QYmI0UQH8Qwta";

    private final UserRepository userRepository;
    private final CartCache cartCache;
    private final JdbcTemplate jdbcTemplate;

    public HardDeleteAdminUserUseCase(UserRepository userRepository, CartCache cartCache, JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.cartCache = cartCache;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void execute(Long currentUserId, Long targetUserId) {
        if (currentUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Không thể tự xóa tài khoản của chính mình");
        }

        User targetUser = userRepository.findById(targetUserId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        SystemAccountPolicy.rejectSystemAccountMutation(targetUser);

        User tombstoneUser = ensureTombstoneUser();
        cartCache.delete(targetUserId);
        jdbcTemplate.update("DELETE FROM loyalty_accounts WHERE user_id = ?", targetUserId);
        jdbcTemplate.update("UPDATE loyalty_transactions SET user_id = ? WHERE user_id = ?", tombstoneUser.id(), targetUserId);
        jdbcTemplate.update("DELETE FROM notifications WHERE user_id = ?", targetUserId);
        jdbcTemplate.update("UPDATE orders SET user_id = ? WHERE user_id = ?", tombstoneUser.id(), targetUserId);
        userRepository.delete(targetUserId);
    }

    private User ensureTombstoneUser() {
        return userRepository.findByEmail(SystemAccountPolicy.TOMBSTONE_EMAIL)
                .map(user -> {
                    if (user.role() == UserRole.USER && "INACTIVE".equals(user.status())) {
                        return user;
                    }
                    return userRepository.save(new User(
                            user.id(),
                            user.email(),
                            user.passwordHash(),
                            user.fullName(),
                            UserRole.USER,
                            "INACTIVE"
                    ));
                })
                .orElseGet(() -> userRepository.save(new User(
                        null,
                        SystemAccountPolicy.TOMBSTONE_EMAIL,
                        TOMBSTONE_PASSWORD_HASH,
                        TOMBSTONE_NAME,
                        UserRole.USER,
                        "INACTIVE"
                )));
    }
}
