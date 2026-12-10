package com.api.service;

// UserManagementService.java
import com.api.domain.User;

import java.util.HashMap;
import java.util.Map;

public class UserManagementService {
    private Map<Integer, User> users;

    public UserManagementService() {
        this.users = new HashMap<>();
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public void removeUser(int userId) {
        users.remove(userId);
    }

    public void updateUser(int userId, User user) {
        users.put(userId, user);
    }

    public User getUser(int userId) {
        return users.get(userId);
    }

    public Map<Integer, User> getUsers() {
        return users;
    }
}
