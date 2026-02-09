package com.eventtix.repositories;

import com.eventtix.entities.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByEmailOrUsername(String email, String name);

    Optional<User> findUserByUsername(String name);
}