package com.example.playgroundAngular.service;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.dto.ChangePasswordRequest;
import com.example.playgroundAngular.dto.UserUpdateRequest;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User register(String username, String email, String rawPassword);

    List<User> getAllUsers(); // solo ADMIN

    User getUserById(Long id, String currentUsername, String currentRole);

    User updateUser(Long id, UserUpdateRequest request, String currentUsername, String currentRole);

    void changePassword(Long id, ChangePasswordRequest request, String currentUsername, String currentRole);

    void deleteUser(Long id, String currentRole);
}
