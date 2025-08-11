package org.example.service;

import org.example.dao.UserDao;
import org.example.exception.UserManagementException;
import org.example.model.User;
import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User createUser(User user) {
        validateUser(user);
        try {
            return userDao.save(user);
        } catch (Exception e) {
            throw new UserManagementException("Failed to create user", e);
        }
    }

    @Override
    public List<User> getAllUsers() {
        try {
            return userDao.findAll();
        } catch (Exception e) {
            throw new UserManagementException("Failed to retrieve users", e);
        }
    }

    @Override
    public Optional<User> getUserById(Long id) {
        try {
            return userDao.findById(id);
        } catch (Exception e) {
            throw new UserManagementException("Failed to retrieve user with id: " + id, e);
        }
    }

    @Override
    public User updateUser(Long id, User userDetails) {
        validateUser(userDetails);

        return userDao.findById(id)
                .map(existingUser -> {
                    existingUser.setName(userDetails.getName());
                    existingUser.setEmail(userDetails.getEmail());
                    existingUser.setAge(userDetails.getAge());
                    try {
                        userDao.update(existingUser);
                        return existingUser;
                    } catch (Exception e) {
                        throw new UserManagementException("Failed to update user with id: " + id, e);
                    }
                })
                .orElseThrow(() -> new UserManagementException("User not found with id: " + id));
    }

    @Override
    public void deleteUser(Long id) {
        try {
            if (userDao.findById(id).isEmpty()) {
                throw new UserManagementException("User not found with id: " + id);
            }
            userDao.delete(id);
        } catch (Exception e) {
            throw new UserManagementException("Failed to delete user with id: " + id, e);
        }
    }

    private void validateUser(User user) {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new UserManagementException("User name cannot be empty");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new UserManagementException("User email cannot be empty");
        }
        if (user.getAge() != null && user.getAge() < 0) {
            throw new UserManagementException("User age cannot be negative");
        }

        boolean emailExists = false;
        for (User u : userDao.findAll()) {
            if (u.getEmail().equalsIgnoreCase(user.getEmail())
                    && ((user.getId() == null) || !u.getId().equals(user.getId()))) {
                emailExists = true;
                break;
            }
        }
        if (emailExists) {
            throw new UserManagementException("Email already exists");
        }
    }
}
