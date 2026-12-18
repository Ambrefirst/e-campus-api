package com.ecampus.api.repository;

import com.ecampus.api.entity.DemandeDocument;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeDocumentRepository extends JpaRepository<DemandeDocument, Integer> {
    List<DemandeDocument> findByEtudiantIdOrderByDateDemandeDesc(Integer etudiantId);
    List<DemandeDocument> findAllByOrderByDateDemandeDesc();
}
