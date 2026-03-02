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
import org.springframework.security.core.GrantedAuthority;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // -------------------------------
    // 1️⃣ Listar usuarios (solo ADMIN)
    // -------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> listUsers() {

        List<UserResponse> users = userService.getAllUsers()
                .stream()
                .map(UserMapper::toResponse)
                .toList();

        return ResponseEntity.ok(users);
    }

    // --------------------------------
    // 2️⃣ Ver usuario por ID
    // --------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userService.getUserById(
                id,
                authentication.getName(),
                extractCurrentRole(authentication)
        );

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

        User updatedUser = userService.updateUser(
                id,
                request,
                authentication.getName(),
                extractCurrentRole(authentication)
        );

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

        userService.changePassword(
                id,
                request,
                authentication.getName(),
                extractCurrentRole(authentication)
        );

        return ResponseEntity.noContent().build();
    }

    // --------------------------------
    // 5️⃣ Eliminar usuario (solo ADMIN)
    // --------------------------------
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication authentication) {

        userService.deleteUser(id, extractCurrentRole(authentication));
        return ResponseEntity.noContent().build();
    }

    /**

     * Obtiene el rol actual del usuario autenticado (ADMIN, USER, etc.)
     * a partir del objeto Authentication que Spring Security guarda
     * en el SecurityContext después del login/JWT.
     */
    private String extractCurrentRole(Authentication authentication) {

        return authentication.getAuthorities()     // 1) Obtiene los permisos/roles del usuario autenticado
                .stream()                          // 2) Convierte la colección en un stream para procesarla

        // 3) Cada autoridad (GrantedAuthority) se transforma en su nombre String
        //    Ejemplo: "ROLE_ADMIN", "ROLE_USER"
       .map(GrantedAuthority::getAuthority)

                // 4) Filtra solo las que realmente son roles (las que empiezan con ROLE_)
                //    Porque Spring también puede tener permisos más específicos
                .filter(authority -> authority.startsWith("ROLE_"))

                // 5) Nos quedamos con el primer rol encontrado
                .findFirst()

                // 6) Quitamos el prefijo "ROLE_" → "ROLE_ADMIN" pasa a "ADMIN"
                //    Esto es importante porque tu lógica de negocio trabaja con "ADMIN"
                .map(authority -> authority.substring("ROLE_".length()))

                // 7) Si por alguna razón no existe rol, asumimos que es un invitado
                .orElse("GUEST");
    }


}
