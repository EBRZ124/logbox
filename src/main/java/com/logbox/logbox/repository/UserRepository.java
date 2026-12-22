package com.logbox.logbox.repository;

import com.logbox.logbox.entity.User;
import com.logbox.logbox.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    List<User> findAllByRole(UserRole role);
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);

}
