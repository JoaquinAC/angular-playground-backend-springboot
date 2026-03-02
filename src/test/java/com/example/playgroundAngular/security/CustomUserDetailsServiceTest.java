package com.example.playgroundAngular.security;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import com.example.playgroundAngular.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserExists() {

        User user = new User(
                "john",
                "john@email.com",
                "encryptedPass",
                Role.ADMIN
        );

        when(userRepository.findByEmail("john@email.com"))
                .thenReturn(Optional.of(user));

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername("john@email.com");

        assertNotNull(userDetails);
        assertEquals("john@email.com", userDetails.getUsername());
        assertEquals("encryptedPass", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN")));

        verify(userRepository).findByEmail("john@email.com");
    }

    @Test
    void loadUserByUsername_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail("notfound@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService
                        .loadUserByUsername("notfound@email.com"));

        verify(userRepository).findByEmail("notfound@email.com");
    }
}
