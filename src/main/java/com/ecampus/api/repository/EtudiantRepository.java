package com.ecampus.api.repository;
import com.ecampus.api.entity.Etudiant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EtudiantRepository extends JpaRepository<Etudiant,Integer> {
    boolean existsByClasseId(Integer classeId);
    Page<Etudiant> findByPrenomContainingIgnoreCaseOrNomContainingIgnoreCase(
        String prenom, String nom, Pageable pageable);
}

