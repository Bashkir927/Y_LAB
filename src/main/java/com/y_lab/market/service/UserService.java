package com.y_lab.market.service;

import com.y_lab.market.model.User;

/**
 * Сервис управления пользователями и аутентификацией.
 */
public interface UserService {

    /**
     * Регистрирует нового пользователя.
     */
    User register(String username, String password, User.Role role);

    /**
     * Аутентифицирует пользователя по логину и паролю.
     */
    User authenticate(String username, String password);

    /**
     * Находит пользователя по имени.
     */
    User findByUsername(String username);

    /**
     * Устанавливает роль пользователю по имени.
     */
    void setRole(String username, User.Role role);
}


