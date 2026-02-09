package com.eventtix.repositories;

import com.eventtix.entities.user.Role;
import com.eventtix.entities.user.RoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(RoleEnum name);
}