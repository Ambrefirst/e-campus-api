package com.ecampus.api.repository;

import com.ecampus.api.entity.FraisScolarite;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraisScolariteRepository extends JpaRepository<FraisScolarite, Integer> {
    List<FraisScolarite> findByEtudiantIdOrderByDateEcheanceAsc(Integer etudiantId);
    List<FraisScolarite> findAllByOrderByDateEcheanceAsc();
}
