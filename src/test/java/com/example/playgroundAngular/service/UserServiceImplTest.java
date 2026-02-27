package com.example.playgroundAngular.service;


import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.dto.RegisterRequest;
import com.example.playgroundAngular.exception.UserAlreadyExistsException;
import com.example.playgroundAngular.exception.UserNotFoundException;
import com.example.playgroundAngular.repository.UserRepository;
import com.example.playgroundAngular.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//es unit testing
public class UserServiceImplTest {
    @ExtendWith(MockitoExtension.class)

        @Mock
        private UserRepository userRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        @InjectMocks
        private UserServiceImpl userService;


    @Test
    void register_ShouldSaveUser_WhenDataIsValid() {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "1234");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encryptedPass");

        userService.register(
                request.username(),
                request.email(),
                request.password()
        );

        verify(passwordEncoder).encode("1234");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "1234");

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register(
                        request.username(),
                        request.email(),
                        request.password()));
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "1234");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register(
                        request.username(),
                        request.email(),
                        request.password()
                ));
    }

    @Test
    void register_ShouldHandleDataIntegrityViolationException() {

        RegisterRequest request = new RegisterRequest("john", "john@email.com", "1234");

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encrypted");

        when(userRepository.save(any(User.class)))
                .thenThrow(DataIntegrityViolationException.class);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register(
                        request.username(),
                        request.email(),
                        request.password()
                ));
    }

    @Test
    void update_ShouldUpdateUser_WhenUserExists() {

        User existingUser = new User(
                "oldName",
                "mail@test.com",
                "pass",
                Role.GUEST
        );

        User updatedUser = new User(
                "newName",
                "newmail@test.com",
                "newPass",
                Role.ADMIN
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existingUser));

        userService.update(1L, updatedUser);

        verify(userRepository).save(existingUser);
    }

    @Test
    void update_ShouldThrowException_WhenUserNotFound() {

        User updatedUser = new User(
                "newName",
                "mail@test.com",
                "pass",
                Role.ADMIN
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.update(1L, updatedUser));
    }

    @Test
    void delete_ShouldDeleteUser_WhenExists() {

        when(userRepository.existsById(1L)).thenReturn(true);

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void delete_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(UserNotFoundException.class,
                () -> userService.delete(1L));
    }
}
