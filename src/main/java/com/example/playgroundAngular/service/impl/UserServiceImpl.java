package com.example.playgroundAngular.service.impl;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
import com.example.playgroundAngular.exception.UserNotFoundException;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    /*
     * Inyección por constructor (mejor práctica).
     */
    public UserServiceImpl(UserRepository userRepository , PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(String username, String email, String rawPassword) {

        // 1️⃣ Validar duplicados

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already in use");
        }

        // 2️⃣ Por ahora guardamos password tal cual (SIN encriptar todavía)
        // Luego lo reemplazaremos por BCrypt.

        User user = new User(
                username,
                email,
                passwordEncoder.encode(rawPassword),
                Role.GUEST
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
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());
        existingUser.setRole(updatedUser.getRole());

        return userRepository.save(existingUser);
    }

    @Override
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found");
        }

        userRepository.deleteById(id);
    }
}
