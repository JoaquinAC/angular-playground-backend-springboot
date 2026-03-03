package com.example.playgroundAngular.service;


import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.dto.ChangePasswordRequest;
import com.example.playgroundAngular.dto.RegisterRequest;
import com.example.playgroundAngular.dto.UserUpdateRequest;
import com.example.playgroundAngular.exception.InvalidCredentialsException;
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
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        @InjectMocks
        private UserServiceImpl userService;


    @Test
    void register_ShouldSaveUserAndEncodePassword_WhenDataIsValid() {
        when(userRepository.existsByEmail("john@email.com")).thenReturn(false);
        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encryptedPass");

        userService.register("john", "john@email.com", "123456");

        verify(passwordEncoder).encode("123456");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {

        when(userRepository.existsByEmail("john@email.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register("john", "john@email.com", "123456"));
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {

        when(userRepository.existsByEmail("john@email.com")).thenReturn(false);
        when(userRepository.existsByUsername("john")).thenReturn(true);


        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register("john", "john@email.com", "123456"));
    }

    @Test
    void register_ShouldHandleDataIntegrityViolationException() {

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encrypted");

        when(userRepository.save(any(User.class))).thenThrow(DataIntegrityViolationException.class);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.register("john", "john@email.com", "123456"));
    }

    @Test
    void updateUser_ShouldUpdateUser_WhenUserExistsAndOwner() {
        User existingUser = new User("oldName", "mail@test.com", "pass", Role.GUEST);
        UserUpdateRequest request = new UserUpdateRequest("newName", "newmail@test.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("newmail@test.com")).thenReturn(false);
        when(userRepository.existsByUsername("newName")).thenReturn(false);

        userService.updateUser(1L, request, "mail@test.com", "GUEST");

        verify(userRepository).save(existingUser);
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        UserUpdateRequest request = new UserUpdateRequest("newName", "newmail@test.com");

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(1L, request, "owner@test.com", "GUEST"));
    }

    @Test
    void changePassword_ShouldThrowException_WhenCurrentPasswordDoesNotMatch() {
        User user = new User("john", "john@email.com", "encoded-pass", Role.GUEST);
        ChangePasswordRequest request = new ChangePasswordRequest("wrong", "newPass123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-pass")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> userService.changePassword(1L, request, "john@email.com", "GUEST"));
    }

    @Test
    void deleteUser_ShouldDeleteUser_WhenAdminAndUserExists() {
        User user = new User("john", "john@email.com", "pass", Role.GUEST);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L, "ADMIN");

        verify(userRepository).delete(user);
    }

    @Test
    void deleteUser_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.deleteUser(1L, "ADMIN"));
    }
}
