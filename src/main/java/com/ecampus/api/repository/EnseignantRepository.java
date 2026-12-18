package com.ecampus.api.repository;
import com.ecampus.api.entity.Enseignant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnseignantRepository extends JpaRepository<Enseignant,Integer> {
    Page<Enseignant> findByPrenomContainingIgnoreCaseOrNomContainingIgnoreCaseOrAdresseMailContainingIgnoreCase(
        String prenom, String nom, String adresseMail, Pageable pageable);
}


