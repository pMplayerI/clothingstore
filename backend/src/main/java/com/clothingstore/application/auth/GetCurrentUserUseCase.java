package com.clothingstore.application.auth;

import com.clothingstore.domain.user.User;
import com.clothingstore.ports.persistence.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetCurrentUserUseCase {

    private final UserRepository userRepository;

    public GetCurrentUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> execute(String email) {
        return userRepository.findByEmail(email);
    }
}
