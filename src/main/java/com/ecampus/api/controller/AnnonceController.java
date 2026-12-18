package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.AnnonceReponse;
import com.ecampus.api.dto.ObjetsApi.AnnonceRequete;
import com.ecampus.api.service.CommunicationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/announcements", "/api/annonces"})
public class AnnonceController {
    private final CommunicationService service;

    public AnnonceController(CommunicationService service) { this.service = service; }

    @GetMapping
    public List<AnnonceReponse> listerPubliees() { return service.annoncesPubliques(); }

    @GetMapping({"/admin", "/administration"})
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public List<AnnonceReponse> listerToutes() { return service.toutesAnnonces(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<AnnonceReponse> creer(@Valid @RequestBody AnnonceRequete requete) {
        AnnonceReponse reponse = service.creerAnnonce(requete);
        return ResponseEntity.created(URI.create("/api/announcements/" + reponse.id())).body(reponse);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public AnnonceReponse modifier(@PathVariable int id, @Valid @RequestBody AnnonceRequete requete) {
        return service.modifierAnnonce(id, requete);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> supprimer(@PathVariable int id) {
        service.supprimerAnnonce(id);
        return ResponseEntity.noContent().build();
    }
}
