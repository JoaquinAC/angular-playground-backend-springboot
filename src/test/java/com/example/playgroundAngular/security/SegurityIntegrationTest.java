package com.example.playgroundAngular.security;

import com.example.playgroundAngular.dto.AuthRequest;
import com.example.playgroundAngular.dto.RegisterRequest;
import com.example.playgroundAngular.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Key;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(SecurityIntegrationTest.TestEndpoints.class)
class SecurityIntegrationTest {

    private static final String TEST_SECRET = "ZHVtbXktc2VjcmV0LWtleS10ZXN0";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;


    @Test
    void register_ShouldBeAccessibleWithoutToken() throws Exception {
        RegisterRequest request = new RegisterRequest("security-register", "security-register@test.com", "123456");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void login_ShouldBeAccessibleWithoutToken() throws Exception {
        userService.register("security-login", "security-login@test.com", "123456");

        AuthRequest request = new AuthRequest();
        request.setUsername("security-login@test.com");
        request.setPassword("123456");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_ShouldReturn401_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_ShouldReturn200_WithValidToken() throws Exception {
        String token = createToken("valid-user@test.com", "GUEST", System.currentTimeMillis() + 60_000);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_ShouldReturn401_WithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_ShouldReturn401_WithExpiredToken() throws Exception {
        String expiredToken = createToken("expired-user@test.com", "GUEST", System.currentTimeMillis() - 5_000);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void demo401Endpoint_ShouldReturn401_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/demo/401"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication is required"));
    }

    @Test
    void demo403Endpoint_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/demo/403"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("You do not have permission to access this resource"));
    }

    @Test
    void demo500Endpoint_ShouldReturn500_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/demo/500"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }

    @Test
    void adminEndpoint_ShouldReturn403_WithGuestRole() throws Exception {
        String guestToken = createToken("guest@test.com", "GUEST", System.currentTimeMillis() + 60_000);

        mockMvc.perform(get("/admin/ping")
                        .header("Authorization", "Bearer " + guestToken))
                .andExpect(status().isForbidden());
    }

    private String createToken(String username, String role, long expirationMillis) {
        Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET));

        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(expirationMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @TestConfiguration
    static class TestEndpoints {
        @Bean
        AdminTestController adminTestController() {
            return new AdminTestController();
        }
    }

    @RestController
    @RequestMapping("/admin")
    static class AdminTestController {
        @GetMapping("/ping")
        public String ping() {
            return "ok";
        }
    }
}