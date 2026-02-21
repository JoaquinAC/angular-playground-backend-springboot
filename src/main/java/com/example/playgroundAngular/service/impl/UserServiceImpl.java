package com.example.playgroundAngular.service.impl;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
import com.example.playgroundAngular.exception.UserNotFoundException;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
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
    @Transactional
    public User register(String username, String email, String rawPassword) {

        // 🔹 1. Normalización
        username = username.trim();
        email = email.trim().toLowerCase();

        // 🔹 2. Validaciones preventivas (fail fast)
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already in use");
        }

        try {
            // 🔹 3. Crear usuario
            User user = new User(
                    username,
                    email,
                    passwordEncoder.encode(rawPassword),
                    Role.GUEST
            );

            // 🔹 4. Guardar (operación atómica dentro de la transacción)
            return userRepository.save(user);

        } catch (DataIntegrityViolationException ex) {

            // 🔹 5. Protección final por si otra transacción insertó al mismo tiempo
            throw new UserAlreadyExistsException("User already exists");
        }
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
