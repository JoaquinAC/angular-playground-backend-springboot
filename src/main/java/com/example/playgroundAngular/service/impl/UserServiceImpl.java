package com.example.playgroundAngular.service.impl;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.dto.ChangePasswordRequest;
import com.example.playgroundAngular.dto.UserUpdateRequest;
import com.example.playgroundAngular.exception.InvalidCredentialsException;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
import com.example.playgroundAngular.exception.UserNotFoundException;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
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
    public List<User> getAllUsers() {
        return userRepository.findAll(); // controlador controlará que sea ADMIN
    }

    @Override
    public User getUserById(Long id, String currentUserEmail, String currentRole) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // control de acceso: propio usuario o ADMIN
        if (!"ADMIN".equals(currentRole) && !user.getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("Forbidden access");
        }

        return user;
    }

    @Override
    public User updateUser(Long id, UserUpdateRequest request, String currentUserEmail, String currentRole) {
        User user = getUserById(id, currentUserEmail, currentRole);

        // Validar unicidad de email y username
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        if (!user.getUsername().equals(request.username()) && userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("Username already in use");
        }

        user.setEmail(request.email());
        user.setUsername(request.username());

        return userRepository.save(user);
    }

    @Override
    public void changePassword(Long id, ChangePasswordRequest request, String currentUserEmail, String currentRole) {
        User user = getUserById(id, currentUserEmail, currentRole);

        // Validar contraseña actual
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        // Guardar nueva contraseña encriptada
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id, String currentRole) {
        if (!"ADMIN".equals(currentRole)) {
            throw new InvalidCredentialsException("Only ADMIN can delete users");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userRepository.delete(user);
    }
}
