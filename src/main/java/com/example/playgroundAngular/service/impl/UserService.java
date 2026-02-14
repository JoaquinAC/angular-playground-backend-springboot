package com.example.playgroundAngular.service.impl;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.service.UserServiceDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserServiceDTO {
    private final UserRepository userRepository;

    /*
     * Inyección por constructor (mejor práctica).
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User register(String username, String email, String rawPassword) {

        // 1️⃣ Validar duplicados

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already in use");
        }

        // 2️⃣ Por ahora guardamos password tal cual (SIN encriptar todavía)
        // Luego lo reemplazaremos por BCrypt.

        User user = new User(
                username,
                email,
                rawPassword,
                "ROLE_USER"
        );

        // 3️⃣ Persistir en base de datos
        return userRepository.save(user);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User update(Long id, User updatedUser) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());
        existingUser.setRole(updatedUser.getRole());

        return userRepository.save(existingUser);
    }

    @Override
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        userRepository.deleteById(id);
    }
}
