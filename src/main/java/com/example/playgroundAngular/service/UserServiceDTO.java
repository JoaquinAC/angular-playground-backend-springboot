package com.example.playgroundAngular.service;

import com.example.playgroundAngular.Entity.User;

import java.util.List;
import java.util.Optional;

public interface UserServiceDTO {
    User register(String username, String email, String rawPassword);

    List<User> findAll();

    Optional<User> findById(Long id);

    User update(Long id, User user);

    void delete(Long id);
}
