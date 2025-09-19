package com.example.pfe2.repository;

import com.example.pfe2.entity.Role;
import com.example.pfe2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    Optional<User> findByUsername(String username);

    List<User> findAllByRolesNotContaining(Role role);  // Find users that do not have the specified role

    Optional<User> findByEmail(String email);
    @Query("SELECT u FROM User u WHERE NOT EXISTS (" +
            "SELECT r FROM u.roles r WHERE r.name IN :roleNames)")
    List<User> findAllExcludingRoles(@Param("roleNames") List<String> roleNames);

    boolean existsByEmail(String email);

    Optional<User> findByVerificationCode(String verificationCode);

    List<User> findByUsernameNot(String username);

}
