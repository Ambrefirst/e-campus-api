package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.EtablissementReponse;
import com.ecampus.api.dto.ObjetsApi.EtablissementRequete;
import com.ecampus.api.service.CommunicationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/institution", "/api/etablissement"})
public class EtablissementController {
    private final CommunicationService service;

    public EtablissementController(CommunicationService service) { this.service = service; }

    @GetMapping
    public EtablissementReponse consulter() { return service.informationsEtablissement(); }

    @PutMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public EtablissementReponse modifier(@Valid @RequestBody EtablissementRequete requete) {
        return service.modifierEtablissement(requete);
    }
}
