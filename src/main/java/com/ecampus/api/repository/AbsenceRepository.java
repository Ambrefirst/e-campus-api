package com.ecampus.api.repository;

import com.ecampus.api.entity.Absence;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AbsenceRepository extends JpaRepository<Absence, Integer> {
    List<Absence> findByEtudiantIdOrderByDateDebutDesc(Integer etudiantId);
    List<Absence> findAllByOrderByDateDebutDesc();
}
