package com.ecampus.api.repository;

import com.ecampus.api.entity.Matiere;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatiereRepository extends JpaRepository<Matiere, Integer> {
    Page<Matiere> findByCodeContainingIgnoreCaseOrNomContainingIgnoreCase(
        String code, String nom, Pageable pageable);
}
