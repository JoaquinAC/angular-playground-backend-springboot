package com.example.playgroundAngular.Controller;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.dto.ChangePasswordRequest;
import com.example.playgroundAngular.dto.UserResponse;
import com.example.playgroundAngular.dto.UserUpdateRequest;
import com.example.playgroundAngular.mapper.UserMapper;
import com.example.playgroundAngular.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Helper para saber si es ADMIN
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // -------------------------------
    // 1️⃣ Listar usuarios (solo ADMIN)
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> listUsers() {

        List<UserResponse> users = userService.getAllUsers()
                .stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    // --------------------------------
    // 2️⃣ Ver usuario por ID
    // --------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable Long id,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .findFirst()
                .orElse("")
                .replace("ROLE_", "");
        String username = authentication.getName();

        User user = userService.getUserById(id, username, role);

        return ResponseEntity.ok(UserMapper.toResponse(user));
    }

    // --------------------------------
    // 3️⃣ Actualizar perfil
    // --------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .findFirst()
                .orElse("")
                .replace("ROLE_", "");
        String username = authentication.getName();

        User updatedUser = userService.updateUser(id, request, username, role);

        return ResponseEntity.ok(UserMapper.toResponse(updatedUser));
    }

    // --------------------------------
    // 4️⃣ Cambiar contraseña
    // --------------------------------
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .findFirst()
                .orElse("")
                .replace("ROLE_", "");
        String username = authentication.getName();

        userService.changePassword(id, request, username, role);

        return ResponseEntity.noContent().build();
    }

    // --------------------------------
    // 5️⃣ Eliminar usuario (solo ADMIN)
    // --------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .findFirst()
                .orElse("")
                .replace("ROLE_", "");

        userService.deleteUser(id, role);

        return ResponseEntity.noContent().build();
    }

}
