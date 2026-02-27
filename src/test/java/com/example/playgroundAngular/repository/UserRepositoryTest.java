package com.example.playgroundAngular.repository;

import com.example.playgroundAngular.Entity.User;
import com.example.playgroundAngular.domain.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Debe guardar usuario correctamente")
    void shouldSaveUserSuccessfully() {

        User user = new User(
                "joaquin",
                "joaquin@test.com",
                "encodedPassword",
                Role.GUEST
        );

        User saved = userRepository.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("joaquin@test.com");
    }

    @Test
    @DisplayName("Debe retornar true si existe email")
    void shouldReturnTrueWhenEmailExists() {

        User user = new User(
                "user1",
                "email@test.com",
                "pass",
                Role.GUEST
        );

        userRepository.save(user);

        boolean exists = userRepository.existsByEmail("email@test.com");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Debe retornar true si existe username")
    void shouldReturnTrueWhenUsernameExists() {

        User user = new User(
                "uniqueUser",
                "unique@test.com",
                "pass",
                Role.GUEST
        );

        userRepository.save(user);

        boolean exists = userRepository.existsByUsername("uniqueUser");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Debe encontrar usuario por email")
    void shouldFindUserByEmail() {

        User user = new User(
                "findme",
                "find@test.com",
                "pass",
                Role.GUEST
        );

        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("find@test.com");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("findme");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando email es duplicado")
    void shouldThrowExceptionWhenEmailIsDuplicated() {

        User user1 = new User(
                "user1",
                "duplicate@test.com",
                "pass",
                Role.GUEST
        );

        User user2 = new User(
                "user2",
                "duplicate@test.com",
                "pass",
                Role.GUEST
        );

        userRepository.save(user1);

        assertThatThrownBy(() -> userRepository.saveAndFlush(user2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando username es duplicado")
    void shouldThrowExceptionWhenUsernameIsDuplicated() {

        User user1 = new User(
                "duplicateUser",
                "email1@test.com",
                "pass",
                Role.GUEST
        );

        User user2 = new User(
                "duplicateUser",
                "email2@test.com",
                "pass",
                Role.GUEST
        );

        userRepository.save(user1);

        assertThatThrownBy(() -> userRepository.saveAndFlush(user2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Debe setear createdAt automáticamente")
    void shouldSetCreatedAtAutomatically() {

        User user = new User(
                "timestampUser",
                "timestamp@test.com",
                "pass",
                Role.GUEST
        );

        User saved = userRepository.save(user);

        assertThat(saved.getCreatedAt()).isNotNull();
    }
}