package com.ecampus.api.repository;

import com.ecampus.api.entity.Seance;
import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeanceRepository extends JpaRepository<Seance, Integer> {
    List<Seance> findByClasseIdOrderByJourAscHeureDebutAsc(Integer classeId);
    List<Seance> findByEnseignantIdOrderByJourAscHeureDebutAsc(Integer enseignantId);
    List<Seance> findByJour(DayOfWeek jour);
}
