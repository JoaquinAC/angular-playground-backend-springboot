package com.example.playgroundAngular.repository;

import com.example.playgroundAngular.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    /*
     * Spring genera automáticamente la query:
     * SELECT u FROM User u WHERE u.email = ?
     */
    Optional<User> findByEmail(String email);

    /*
     * Devuelve true si existe un usuario con ese email.
     * Ideal para validar antes de registrar.
     */
    boolean existsByEmail(String email);

    /*
     * Devuelve true si existe un usuario con ese username.
     */
    boolean existsByUsername(String username);

}
