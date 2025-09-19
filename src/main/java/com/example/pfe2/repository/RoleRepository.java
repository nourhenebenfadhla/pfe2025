package com.example.pfe2.repository;

import com.example.pfe2.entity.Employee;
import com.example.pfe2.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);  // Retourne un Optional

}
