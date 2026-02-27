package com.example.playgroundAngular.service;

import com.example.playgroundAngular.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {

    private JwtService jwtService;

    private final String SECRET = "ZHVtbXktc2VjcmV0LWtleS1mb3ItZGV2"; // el mismo del yml

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();

        // Inyectar secret manualmente
        Field secretField = JwtService.class.getDeclaredField("secretKey");
        secretField.setAccessible(true);
        secretField.set(jwtService, SECRET);
    }

    @Test
    void generateToken_ShouldGenerateValidToken() {
        String token = jwtService.generateToken("john", "ADMIN");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        String token = jwtService.generateToken("john", "ADMIN");

        String username = jwtService.extractUsername(token);

        assertEquals("john", username);
    }

    @Test
    void extractRole_ShouldReturnCorrectRole() {
        String token = jwtService.generateToken("john", "ADMIN");

        String role = jwtService.extractRole(token);

        assertEquals("ADMIN", role);
    }

    @Test
    void isTokenValid_ShouldReturnTrue_WhenTokenIsValid() {
        String token = jwtService.generateToken("john", "ADMIN");

        boolean isValid = jwtService.isTokenValid(token, "john");

        assertTrue(isValid);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenUsernameDoesNotMatch() {
        String token = jwtService.generateToken("john", "ADMIN");

        boolean isValid = jwtService.isTokenValid(token, "mike");

        assertFalse(isValid);
    }

    @Test
    void token_ShouldBeExpired_WhenExpirationTimePassed() throws Exception {

        // Inyectar expiración corta (1 segundo)
        Field expirationField = JwtService.class.getDeclaredField("jwtExpiration");
        expirationField.setAccessible(true);
        expirationField.set(jwtService, 1000L); // 1 segundo

        String token = jwtService.generateToken("john", "ADMIN");

        // Esperar más de 1 segundo
        Thread.sleep(1500);

        boolean isValid = jwtService.isTokenValid(token, "john");

        assertFalse(isValid);
    }

    @Test
    void extractUsername_ShouldThrowException_WhenTokenInvalid() {

        String invalidToken = "invalid.token.value";

        assertThrows(Exception.class,
                () -> jwtService.extractUsername(invalidToken));
    }
}
