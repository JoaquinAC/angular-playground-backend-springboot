package com.example.playgroundAngular.Controller;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.dto.*;
import com.example.playgroundAngular.mapper.UserMapper;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.security.JwtService;
import com.example.playgroundAngular.service.AuthService;
import com.example.playgroundAngular.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService , AuthService authService ) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        User createdUser = userService.register(
                request.username(),
                request.email(),
                request.password()
        );

        UserResponse response = UserMapper.toResponse(createdUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {

        String token = authService.login(
                request.getUsername(),
                request.getPassword()
        );
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));
    }


}

