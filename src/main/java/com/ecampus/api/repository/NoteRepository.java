package com.ecampus.api.repository;
import com.ecampus.api.entity.Note;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NoteRepository extends JpaRepository<Note,Integer> {
    List<Note> findByEtudiantIdOrderByDateEnregistrementDesc(Integer etudiantId);
    List<Note> findByEnseignantIdOrderByDateEnregistrementDesc(Integer enseignantId);
    Page<Note> findByEtudiant_PrenomContainingIgnoreCaseOrEtudiant_NomContainingIgnoreCaseOrMatiere_NomContainingIgnoreCase(
        String prenom, String nom, String matiere, Pageable pageable);
}
