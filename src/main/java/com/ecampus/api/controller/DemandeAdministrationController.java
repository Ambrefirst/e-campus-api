package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.DemandeDocumentReponse;
import com.ecampus.api.dto.ObjetsApi.DemandeTraitementRequete;
import com.ecampus.api.service.ServiceScolaire;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/document-requests", "/api/demandes"})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class DemandeAdministrationController {
    private final ServiceScolaire service;

    public DemandeAdministrationController(ServiceScolaire service) {
        this.service = service;
    }

    @GetMapping
    public List<DemandeDocumentReponse> lister() {
        return service.listerToutesDemandes();
    }

    @PatchMapping("/{id}")
    public DemandeDocumentReponse traiter(
        @PathVariable int id,
        @Valid @RequestBody DemandeTraitementRequete requete
    ) {
        return service.traiterDemandeDocument(id, requete);
    }
}
