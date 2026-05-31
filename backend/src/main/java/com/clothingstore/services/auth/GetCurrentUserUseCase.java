package com.clothingstore.services.auth;

import com.clothingstore.models.user.User;
import com.clothingstore.repositories.persistence.user.UserRepository;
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
