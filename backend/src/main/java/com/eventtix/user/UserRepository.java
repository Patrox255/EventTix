package com.eventtix.user;

import com.eventtix.user.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByEmailOrUsername(String email, String name);

    Optional<User> findUserByUsername(String name);

    @Modifying
    @Query("update User u set u.role = (select r from Role r where r.name = :roleStr) where u.id = :userId")
    void changeRoleById(Integer userId, String roleStr);

    @Query("""
        select u from User u
        where u.id = :userId
    """)
    @EntityGraph(attributePaths = {
            "orderBillingDetails",
            "defaultOrderBillingDetails"
    })
    Optional<User> findUserByIdWithOrderBillingDetails(Integer userId);
}