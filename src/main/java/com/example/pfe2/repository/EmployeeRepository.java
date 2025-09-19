package com.example.pfe2.repository;


import com.example.pfe2.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // Recherche un employé par son nom d'utilisateur
    Optional<Employee> findByUsername(String username);

    Optional<Employee> findByEmail(String email);

}
