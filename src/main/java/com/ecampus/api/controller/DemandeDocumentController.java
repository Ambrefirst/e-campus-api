package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.DemandeDocumentReponse;
import com.ecampus.api.dto.ObjetsApi.DemandeDocumentRequete;
import com.ecampus.api.service.ServiceScolaire;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping({
    "/api/students/{etudiantId}/document-requests",
    "/api/etudiants/{etudiantId}/demandes"
})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class DemandeDocumentController {
    private final ServiceScolaire service;

    public DemandeDocumentController(ServiceScolaire service) {
        this.service = service;
    }

    @GetMapping
    public List<DemandeDocumentReponse> lister(@PathVariable int etudiantId) {
        return service.listerDemandesEtudiant(etudiantId);
    }

    @GetMapping("/{demandeId}")
    public DemandeDocumentReponse obtenir(
        @PathVariable int etudiantId,
        @PathVariable int demandeId
    ) {
        return service.obtenirDemandeDocument(etudiantId, demandeId);
    }

    @PostMapping
    public ResponseEntity<DemandeDocumentReponse> creer(
        @PathVariable int etudiantId,
        @Valid @RequestBody DemandeDocumentRequete requete
    ) {
        DemandeDocumentReponse reponse = service.creerDemandeDocument(etudiantId, requete);
        URI emplacement = URI.create("/api/students/" + etudiantId + "/document-requests/" + reponse.id());
        return ResponseEntity.created(emplacement).body(reponse);
    }

    @DeleteMapping("/{demandeId}")
    public ResponseEntity<Void> annuler(
        @PathVariable int etudiantId,
        @PathVariable int demandeId
    ) {
        service.annulerDemandeDocument(etudiantId, demandeId);
        return ResponseEntity.noContent().build();
    }
}
