package com.smartspend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartspend.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Optional = "a User, or nothing if not found"
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}