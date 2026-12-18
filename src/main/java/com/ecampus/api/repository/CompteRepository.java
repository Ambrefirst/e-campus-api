package com.ecampus.api.repository;

import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.Compte.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<Compte, Integer> {
    Optional<Compte> findByIdentifiant(String identifiant);
    boolean existsByIdentifiant(String identifiant);
    boolean existsByRole(Role role);
    List<Compte> findByRole(Role role);
}
