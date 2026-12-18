package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.EnseignantReponse;
import com.ecampus.api.dto.ObjetsApi.EnseignantRequete;
import com.ecampus.api.dto.ObjetsApi.PageReponse;
import com.ecampus.api.service.ServiceScolaire;
import tools.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping({"/api/teachers", "/api/enseignants"})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class EnseignantController {
    private final ServiceScolaire service;
    public EnseignantController(ServiceScolaire service) { this.service = service; }
    @GetMapping public List<EnseignantReponse> lister() { return service.listerEnseignants(); }
    @GetMapping("/page") public PageReponse<EnseignantReponse> listerPage(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size,
        @RequestParam(name = "taille", required = false) Integer taille,
        @RequestParam(required = false) String q
    ) { return service.listerEnseignantsPage(page, taille == null ? size : taille, q); }
    @GetMapping("/{id}") public EnseignantReponse obtenir(@PathVariable int id) { return service.obtenirEnseignant(id); }
    @PostMapping public ResponseEntity<EnseignantReponse> creer(@Valid @RequestBody EnseignantRequete requete) {
        EnseignantReponse reponse = service.creerEnseignant(requete);
        return ResponseEntity.created(URI.create("/api/teachers/" + reponse.id())).body(reponse);
    }
    @PutMapping("/{id}") public EnseignantReponse remplacer(@PathVariable int id, @Valid @RequestBody EnseignantRequete requete) { return service.remplacerEnseignant(id, requete); }
    @PatchMapping("/{id}") public EnseignantReponse modifierPartiellement(@PathVariable int id, @RequestBody JsonNode patch) { return service.modifierPartiellementEnseignant(id, patch); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> supprimer(@PathVariable int id) { service.supprimerEnseignant(id); return ResponseEntity.noContent().build(); }
}
