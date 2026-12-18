package com.ecampus.api.repository;

import com.ecampus.api.entity.Classe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClasseRepository extends JpaRepository<Classe, Integer> {
    boolean existsByCode(String code);
}
