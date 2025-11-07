package com.y_lab.market.service.impl;

import com.y_lab.market.model.User;
import com.y_lab.market.repository.UserRepository;
import com.y_lab.market.service.UserService;
import com.y_lab.market.exception.EntityNotFoundException;

import java.util.Objects;

/**
 * Реализация {@link UserService} на базе in-memory репозитория.
 */
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    @Override
    public User register(String username, String password, User.Role role) {
        User user = new User(null, username, password, role);
        return userRepository.save(user);
    }

    @Override
    public User authenticate(String username, String password) {
        return userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
    }

    @Override
    public void setRole(String username, User.Role role) {
        User user = findByUsername(username);
        user.setRole(role);
        userRepository.save(user);
    }
}


