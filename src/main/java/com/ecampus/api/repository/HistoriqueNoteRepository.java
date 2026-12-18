package com.ecampus.api.repository;

import com.ecampus.api.entity.HistoriqueNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriqueNoteRepository extends JpaRepository<HistoriqueNote, Integer> {
    List<HistoriqueNote> findByNoteIdOrderByDateModificationDesc(Integer noteId);
}
