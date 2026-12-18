package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.MatiereReponse;
import com.ecampus.api.dto.ObjetsApi.MatiereRequete;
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
@RequestMapping({"/api/subjects", "/api/matieres"})
@PreAuthorize("hasAnyRole('ADMINISTRATOR', 'TEACHER', 'STUDENT')")
public class MatiereController {
    private final ServiceScolaire service;
    public MatiereController(ServiceScolaire service) { this.service = service; }
    @GetMapping public List<MatiereReponse> lister() { return service.listerMatieres(); }
    @GetMapping("/page") public PageReponse<MatiereReponse> listerPage(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size,
        @RequestParam(name = "taille", required = false) Integer taille,
        @RequestParam(required = false) String q
    ) { return service.listerMatieresPage(page, taille == null ? size : taille, q); }
    @GetMapping("/{id}") public MatiereReponse obtenir(@PathVariable int id) { return service.obtenirMatiere(id); }
    @PostMapping @PreAuthorize("hasRole('ADMINISTRATOR')") public ResponseEntity<MatiereReponse> creer(@Valid @RequestBody MatiereRequete requete) {
        MatiereReponse reponse = service.creerMatiere(requete);
        return ResponseEntity.created(URI.create("/api/subjects/" + reponse.id())).body(reponse);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public MatiereReponse remplacer(@PathVariable int id, @Valid @RequestBody MatiereRequete requete) { return service.remplacerMatiere(id, requete); }
    @PatchMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public MatiereReponse modifierPartiellement(@PathVariable int id, @RequestBody JsonNode patch) { return service.modifierPartiellementMatiere(id, patch); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public ResponseEntity<Void> supprimer(@PathVariable int id) { service.supprimerMatiere(id); return ResponseEntity.noContent().build(); }
}
