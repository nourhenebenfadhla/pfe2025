package com.example.pfe2.repository;

import com.example.pfe2.entity.CertificationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificationRequestRepository extends JpaRepository<CertificationRequest, Long> {

    // Vérifier si un CSR existe déjà pour un utilisateur donné
    boolean existsByUsername(String username);


    Optional<CertificationRequest> findByUsername(String username);
}
