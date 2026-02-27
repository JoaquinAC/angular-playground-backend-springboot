package com.example.playgroundAngular.controller;
import com.example.playgroundAngular.Controller.AuthController;
import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.dto.LoginRequest;
import com.example.playgroundAngular.dto.RegisterRequest;
import com.example.playgroundAngular.exception.GlobalExceptionHandler;
import com.example.playgroundAngular.exception.InvalidCredentialsException;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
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

@WebMvcTest(AuthController.class)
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

    // =========================
    // REGISTER
    // =========================

    @Test
    void register_ShouldReturn201_WhenValidRequest() throws Exception {

        RegisterRequest request =
                new RegisterRequest("john", "john@email.com", "123456");

        User user = new User("john", "john@email.com", "encoded", Role.GUEST);

        when(userService.register("john", "john@email.com", "123456"))
                .thenReturn(user);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void register_ShouldReturn400_WhenValidationFails() throws Exception {

        RegisterRequest request =
                new RegisterRequest("", "bad-email", "123");

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.username").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.password").exists());
    }

    @Test
    void register_ShouldReturn409_WhenUserAlreadyExists() throws Exception {

        RegisterRequest request =
                new RegisterRequest("john", "john@email.com", "123456");

        when(userService.register(any(), any(), any()))
                .thenThrow(new UserAlreadyExistsException("User already exists"));

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("User already exists"));
    }

    // =========================
    // LOGIN
    // =========================

    @Test
    void login_ShouldReturn200AndToken_WhenValidCredentials() throws Exception {

        LoginRequest request =
                new LoginRequest("john@email.com", "123456");

        when(authService.login("john@email.com", "123456"))
                .thenReturn("fake-jwt-token");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token")
                        .value("fake-jwt-token"));
    }

    @Test
    void login_ShouldReturn401_WhenInvalidCredentials() throws Exception {

        LoginRequest request =
                new LoginRequest("john@email.com", "wrong");

        when(authService.login(any(), any()))
                .thenThrow(new InvalidCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid credentials"));
    }
}