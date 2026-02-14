package com.example.playgroundAngular.Controller;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.service.impl.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * @RestController
 * Combina @Controller + @ResponseBody
 * Devuelve JSON automáticamente
 */
@RestController

/*
 * Ruta base del controlador
 */
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    // Inyección por constructor
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /*
     * Endpoint para registrar usuario
     *
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User request) {

        User createdUser = userService.register(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok(createdUser);
    }
}
