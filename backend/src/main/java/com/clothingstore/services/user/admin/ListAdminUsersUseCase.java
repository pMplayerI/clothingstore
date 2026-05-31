package com.clothingstore.services.user.admin;

import com.clothingstore.models.user.User;
import com.clothingstore.repositories.persistence.user.UserRepository;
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
