package com.ruralaid.service;

import com.ruralaid.dao.UserDAO;
import com.ruralaid.exception.InvalidInputException;
import com.ruralaid.model.User;
import com.ruralaid.util.InputValidator;

import java.util.List;
import java.util.Optional;

public class UserService {
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User create(User user) {
        validateUser(user);
        return userDAO.create(user);
    }

    public Optional<User> findById(long id) {
        return userDAO.findById(id);
    }

    public List<User> findAll() {
        return userDAO.findAll();
    }

    public User update(User user) {
        validateUser(user);
        return userDAO.update(user);
    }

    public boolean delete(long id) {
        return userDAO.delete(id);
    }

    private void validateUser(User user) {
        InputValidator.requireNonNull(user, "user");
        InputValidator.requireNonEmpty(user.getName(), "name");
        InputValidator.requireEmail(user.getEmail(), "email");
        InputValidator.requireNonEmpty(user.getPhone(), "phone");
        if (user.getRole() == null) {
            throw new InvalidInputException("role is required");
        }
    }
}
