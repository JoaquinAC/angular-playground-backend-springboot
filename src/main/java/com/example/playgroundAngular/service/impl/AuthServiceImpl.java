package com.example.playgroundAngular.service.impl;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.exception.InvalidCredentialsException;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.security.JwtService;
import com.example.playgroundAngular.service.AuthService;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public String login(String username, String password) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            password
                    )
            );

            System.out.println("AUTH OK");
        } catch (AuthenticationException ex) {
            ex.printStackTrace();   // 👈 IMPORTANTE
            throw new InvalidCredentialsException("Invalid username or password");
        }

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        return jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );
    }
}
