package com.clothingstore.services.auth;

import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegisterUserUseCase {

    private static final String INACTIVE_STATUS = "INACTIVE";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserUseCase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User execute(String email, String password, String fullName) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email already exists");
        }

        return userRepository.save(new User(
                null,
                normalizedEmail,
                passwordEncoder.encode(password),
                fullName.trim(),
                UserRole.USER,
                INACTIVE_STATUS
        ));
    }
}
