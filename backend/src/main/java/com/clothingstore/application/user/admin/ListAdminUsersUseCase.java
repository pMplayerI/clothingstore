package com.clothingstore.application.user.admin;

import com.clothingstore.domain.user.User;
import com.clothingstore.ports.persistence.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAdminUsersUseCase {

    private final UserRepository userRepository;

    public ListAdminUsersUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> execute() {
        return userRepository.findAll();
    }
}
