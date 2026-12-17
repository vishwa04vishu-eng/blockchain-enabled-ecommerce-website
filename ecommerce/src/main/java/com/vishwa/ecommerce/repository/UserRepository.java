package com.vishwa.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishwa.ecommerce.entity.Role;
import com.vishwa.ecommerce.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // SELECT COUNT(*) FROM users WHERE role = ?
    long countByRole(Role role);
}