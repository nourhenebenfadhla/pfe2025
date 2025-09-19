package com.example.pfe2.repository;

import com.example.pfe2.entity.Minute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MinuteRepository extends JpaRepository<Minute, Long> {
    List<Minute> findByEmployeeId(Long employeeId);
    Optional<Minute> findByCoddemins(Long coddemins);

}


