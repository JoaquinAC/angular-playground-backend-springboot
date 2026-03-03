package com.example.playgroundAngular.controller;
import com.example.playgroundAngular.Controller.AuthController;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.dto.AuthRequest;
import com.example.playgroundAngular.dto.LoginRequest;
import com.example.playgroundAngular.dto.RegisterRequest;
import com.example.playgroundAngular.exception.GlobalExceptionHandler;
import com.example.playgroundAngular.exception.InvalidCredentialsException;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
import com.example.playgroundAngular.security.JwtService;
import com.example.playgroundAngular.service.AuthService;
import com.example.playgroundAngular.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(
        controllers = AuthController.class,
        excludeAutoConfiguration = {
                org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
                org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class
        }
)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    // =========================
    // REGISTER
    // =========================

    @Test
    void register_ShouldReturn201_WhenValidRequest() throws Exception {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "123456");
        User user = new User("john", "john@email.com", "encoded", Role.GUEST);

        when(userService.register("john", "john@email.com", "123456")).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("john"));
    }

    @Test
    void register_ShouldReturn400_WhenEmailInvalid() throws Exception {
            RegisterRequest request = new RegisterRequest("john", "bad-email", "123456");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.email").exists());
    }

    @Test
    void register_ShouldReturn400_WhenPasswordTooShort() throws Exception {
        RegisterRequest request = new RegisterRequest("john", "john@email.com", "123");

                mockMvc.perform(post("/api/auth/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.password").exists());
    }

    @Test
    void register_ShouldReturn400_WhenUsernameInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest("", "john@email.com", "123456");

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.username").exists());
    }

    @Test
    void register_ShouldReturn409_WhenUserAlreadyExists() throws Exception {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "123456");

        when(userService.register(any(), any(), any()))
                .thenThrow(new UserAlreadyExistsException("User already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User already exists"));

    }



    // =========================
    // LOGIN
    // =========================

    @Test
    void login_ShouldReturn200AndToken_WhenValidCredentials() throws Exception {

        AuthRequest request = new AuthRequest();
        request.setUsername("john@email.com");
        request.setPassword("123456");

        when(authService.login("john@email.com", "123456")).thenReturn("fake-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"));
    }

    @Test
    void login_ShouldReturn401_WhenInvalidCredentials() throws Exception {

        AuthRequest request = new AuthRequest();
        request.setUsername("john@email.com");
        request.setPassword("wrongpass");

        when(authService.login(any(), any()))
                .thenThrow(new InvalidCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }
}